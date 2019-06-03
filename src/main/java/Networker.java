/**
 * @(#)Networker.java
 *
 * for non-guest users
 *
 * @ST
 * @version 1.00 2019/3/10
 */
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.OutputStreamWriter;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.nio.file.Files;

public class Networker {

	int portNumber, sidePort;
	boolean serverRunning = false, isSupervisor = false;
	String supervisorIP;
	String[] headers, fields;
	//ServerSocket ss;

	ArrayList<ServerSocket> sideServers;

	volatile int connectCount;
	volatile Crypt cry;
	volatile ArrayList<Integer> knownHosts;

	final int TIMEOUT = 5000, LENGTHBYTES = 4, DEFAULT_TRIES = 10;
	//final String ENCODING = "UTF-8", LND = "\r\n", HS = "22070505";

	/////

	boolean[] availablePorts;
	int startingPort, lengthBytes = 4;
	String SERVER_IP;
	ServerSocket ss;
	//Crypt cry;
	long key;
	final String HS = "22070505";
	String wd, lnd = "\r";
	volatile ArrayList<Socket> clients;
	volatile ArrayList<Integer> idleClients, busyClients;

	/*
    public Networker(int portNumber) {
    	this.portNumber = portNumber;
    	initHeaders();
    	initFields();
    	knownHosts = new ArrayList<Integer>();
    	cry = new Crypt();
    	initSupervisor();
    	startServer();
    }*/

	public Networker(int connectionAcceptPortNumber, int startingPort, int portsSize, String SERVER_IP, String workingDir) {
		this.portNumber = portNumber;
		availablePorts = new boolean[portsSize];
		for(int i = 0; i<availablePorts.length; i++) availablePorts[i] = true;
		this.startingPort = startingPort;
		this.SERVER_IP = SERVER_IP;
		key = System.currentTimeMillis();
		//notice, this key will be used throughout the handshakes and will not be updated (it's very unnecessary)
		cry = new Crypt(key);
		wd = workingDir;
		clients = new ArrayList<Socket>();
		idleClients = new ArrayList<>();
		busyClients = new ArrayList<>();
	}

	public Networker(String workingDir) {
		this(2905, 60000, 100, tools.getLocalIP(), workingDir);
	}

	public void startServerThread() {
		try {
			ss = new ServerSocket(portNumber, 50, InetAddress.getByName(SERVER_IP));
			Thread sv = new ServerThread(ss);
			sv.start();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	public int getClientCount() {
		return clients.size();
	}

	private class ServerThread extends Thread {
		ServerSocket ssocket;

		public ServerThread(ServerSocket ssocket) {
			this.ssocket = ssocket;
		}

		public void run() {
			try {
				while(true) {
					Socket s = ssocket.accept();
					Thread cl = new ClientHandler(s);
					cl.start();
				}
			} catch(Exception e) {
				e.printStackTrace();
			}
		}
	}

	private class ClientHandler extends Thread {
		//handle the incoming/outgoing connections here.
		private Socket s;

		public ClientHandler(Socket s) {
			this.s = s;
		}

		public void run() {
			try {
				//handshake and synchronize
				if(!Networker.this.handleClient(s)) {
					s.close();
					return;
				}
				Networker.this.addClient(s);
			} catch(Exception e) {
				e.printStackTrace();
			}
		}
	}

	public void addClient(Socket s) {
		clients.add(s);
		idleClients.add(clients.size()-1);
	}

	public int firstAvailableClient() {
		if(idleClients.isEmpty()) return -1;
		else return idleClients.get(0);
	}

	public double solveToWorker(int index, ArrayList<Order> orders, int mainClusterIndex) {
		return solveWorkToClient(clients.get(index), orders, mainClusterIndex);
	}

	public double solveWorkToClient(Socket s, ArrayList<Order> orders, int mainClusterIndex) {
		//make client busy:
		int index = clients.indexOf(s);
		idleClients.remove(index);
		busyClients.add(index);
		//check if files have been modified since the start:
		String cmd = "SOLVE " + mainClusterIndex + " ";
		int[] orderIndecies = new int[orders.size()];
		for(int i = 0; i<orders.size(); i++) orderIndecies[i] = orders.get(i).orderIndex;
		cmd += Arrays.toString(orderIndecies);
		//send the command:
		println(s, cmd);
		//return the solution:
		return Double.parseDouble(readLines(s));
	}

	public String readLines(Socket s) {
		//reads until line end is seen:
		String ret  = "", line;
		while((line = readLine(s)).compareTo(lnd) != 0) ret += line + "\n";
		return ret;
	}

	public String readLine(Socket s) {
		try {
			return (new BufferedReader(new InputStreamReader(s.getInputStream()))).readLine();
		} catch(Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public void println(Socket s, String cont) {
		try {
			(new PrintWriter(s.getOutputStream())).println(cont);
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	public boolean handleClient(Socket s) {
		try {
			//initializations:
			BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));
			PrintWriter pw = new PrintWriter(s.getOutputStream());
			//handshake first:
			if(!handshake(s)) return false;
			//synchronize files:
			synchronizeAllFiles(s);
			//return true and make client wait for instructions:
			return true;
		} catch(Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	public void synchronizeAllFiles(Socket s) {
		/* Headers:
		 * Send <FILE fname:path/from/wd/file.txt> to specify filenames, followed by the sendFile method,
		 * paths will have to be created by the 'client' automatically.
		 */
		String path = System.getProperty("user.dir") + System.getProperty("file.seperator") + wd;
		try {
			//read the files to send:
			ArrayList<File> files = new ArrayList<File>(tools.getAllFiles(new File(path)));
			//ask the ftp port of client:
			println(s, "GETPORT");
			//get the ftp port of client (it should send with pw.writeln()):
			int clientPortId = Integer.parseInt(readLine(s).split(" ")[1]);
			//client IP:
			String client_ip = s.getInetAddress().getHostAddress();
			//send files:
			for(int i = 0; i<files.size(); i++) {
				//prepare the fname:
				String fpath = files.get(i).getAbsolutePath().substring(path.length());
				//send the filename through the socket:
				println(s, "FILE " + fpath);
				//get the payload:
				byte[] payload = fileToPayloadEncrypted(files.get(i));
				//send it:
				sendByteArray(payload, client_ip, clientPortId);
				//wait for the code (200: success, 400: error):
				String resp = readLine(s);
				if(resp.compareTo("200") != 0) {
					//on error, resend the file: (potentially bad)
					i--;
					continue;
				}
			}
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	public byte[] fileToPayload(File f) {
		try {
			//read the file into array:
			byte[] fileArray = Files.readAllBytes(f.toPath());
			//add the lengthHeader:
			byte[] ret = addLengthHeader(fileArray);
			//return:
			return ret;
		} catch(Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public byte[] fileToPayloadEncrypted(File f) {
		try {
			//read the file into array:
			byte[] fileArray = Files.readAllBytes(f.toPath());
			//encrypt it:
			byte[] encryptedArray = cry.encrypt(fileArray);
			//add the lengthHeader:
			byte[] ret = addLengthHeader(encryptedArray);
			//return:
			return ret;
		} catch(Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public byte[] addLengthHeader(byte[] arr) {
		byte[] ret = new byte[arr.length + lengthBytes];
		//find out the length in bytes:
		byte[] lengthHeader = toByteArray(arr.length);
		//copy it into the ret:
		System.arraycopy(lengthHeader, 0, ret, 0, lengthBytes);
		//copy the arr into the ret:
		System.arraycopy(arr, 0, ret, lengthBytes, arr.length);
		return ret;
	}

	public void sendByteArray(byte[] cont, String ip, int portId) {
		try {
			//create socket:
			Socket s = new Socket(ip, portId);
			//io:
			OutputStream out = s.getOutputStream();
			//hopefully there's no buffer size in outputstream, write it:
			out.write(cont);
			out.close();
			s.close();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	public int toInt(byte[] arr) {
		int val = 0;
		for (int i = 0; i < arr.length; i++) {
			val=val<<8;
			val=val|(arr[i] & 0xFF);
		}
		return val;
	}

	public byte[] toByteArray(long number) {
		return ByteBuffer.allocate(lengthBytes).putLong(number).array();
	}

	public boolean handshake(Socket s) {
		try {
			//send the key uncrypted:
			println(s, key + "");
			//calculate the response:
			byte[] encryptedHS = cry.encrypt(HS);
			//now it should encrypt the HS and send us, read response:
			byte[] response = readLine(s).getBytes();
			//compare:
			return tools.byteArrayEqual(encryptedHS, response);
		} catch(Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	public boolean hasIdleClient() {
		return !idleClients.isEmpty();
	}

	public double solveWork(ArrayList<Order> orderInds, int clusterType) {
		//find the available worker:
		int workerToSend = firstAvailableClient();
		//0: tr, >0: clusterIndex
		return solveToWorker(workerToSend, orderInds, clusterType);
	}



//	public ArrayList<Action> solveForDay(Date date, MainModel mainModel) {
//
//	}

//	public double evaluateMainClusterChromosome(final )
    
    /*
    public void addToKnownHosts(int ind) {
    	knownHosts.add(ind);
    }
    
    public void removeKnownHost(int ind) {
    	knownHosts.remove(Integer.valueOf(ind));
    }
    
    public void startServer() {
    	if(!serverRunning && isSupervisor) {
    		try {
		    	ss = new ServerSocket(portNumber);
		    	sidePort = portNumber + 2207;
		    	connectCount = 0;
		    	Thread servThread = new Server();
		    	servThread.start();
		    	serverRunning = true;
    		} catch(Exception e) {
    			LG.writeToConsole("Error while starting server, " + e.toString());
    			e.printStackTrace();
    		}
    	} else {
    		LG.writeToConsole("Server is already running");
    	}
    }
    
    public void killServerThread() {
    	try {
    		ss.close();
    		serverRunning = false;
    	} catch(Exception e) {
    		LG.writeToConsole("Error while terminating server, " + e.toString());
    		e.printStackTrace();
    	}
    }
    
    private class ClientHandler extends Thread {
    	//handle the incoming/outgoing connections here.
    	private InputStream in;
    	private OutputStream out;
    	private Socket s;
    	
    	public ClientHandler(Socket s, InputStream in, OutputStream out) {
    		this.in = in;
    		this.out = out;
    		this.s = s;
    	}
    	
    	public void run() {
    		Networker.this.handleClient(in, out);
    		in.close();
    		out.close();
    		s.close();
    	}
    }
    
    public String toString(byte[] arr) {
    	try {
    		return new String(arr, ENCODING);
    	} catch(Exception e) {
    		LG.writeToConsole("Error while decoding, " + e.toString());
    		e.printStackTrace();
    		return null;
    	}
    }
    
    public int toInt(byte[] arr) {
        int val = 0;
        for (int i = 0; i < arr.length; i++) {
            val=val<<8;
            val=val|(arr[i] & 0xFF);
        }
        return val;
    }
    
    public byte[] readIncomingArray(InputStream in) {
    	try {
	    	byte[] b = new byte[LENGTHBYTES];
	    	in.read(b);
	    	int length = toInt(b);
	    	byte[] d = new byte[length];
	    	in.read(d);
	    	return d;
    	} catch(Exception e) {
    		LG.writeToConsole("Error while reading data, " + e.toString());
    		e.printStackTrace();
    		return null;
    	}
    }
    
    public void sendACK(OutputStream out) {
		try {
			writeString(out, headers[0]);
		} catch(Exception e) {
			LG.writeToConsole("Error while sending ACK");
			e.printStackTrace();
		}
    }
    
    public String readString(InputStream in) {
    	String r = toString(readIncomingArray(in));
    	return r.substring(0, r.length() - LND.length());
    }
    
    public boolean writeArray(OutputStream out, byte[] arr) {
    	try {
    		byte[] toWrite = new byte[arr.length + LENGTHBYTES];
    		byte[] lengthBytesArr = ByteBuffer.allocate(LENGTHBYTES).putInt(arr.length).array();
    		System.arraycopy(lengthBytesArr, 0, toWrite, 0, LENGTHBYTES);
    		System.arraycopy(arr, 0, toWrite, LENGTHBYTES, arr.length);
	    	out.write(toWrite);
	    	return true;
    	} catch(Exception e) {
    		LG.writeToConsole("Error while sending data, " + e.toString());
    		e.printStackTrace();
    		return false;
    	}
    }
    
    public byte[] toByteArray(String text) {
    	return text.getBytes(ENCODING);
    }
    
    public boolean writeString(OutputStream out, String text) {
    	return writeArray(out, toByteArray(text + LND));
    }
    
    public void writeString(InputStream in, OutputStream out, String text) {
    	writeString(in, out, text, DEFAULT_TRIES);
    }
    
    public void writeString(InputStream in, OutputStream out, String text, int tries) {
    	writeString(out, text);
    	int k = 1;
    	boolean ch;
    	while(!(ch = responseACK(in)) && k < tries) {
    		writeString(out, text);
    	}
    	if(!ch) LG.writeToConsole("Error while ACK'ing " + text);
    }
    
    public boolean responseACK(InputStream in) {
    	return readString(in).compareTo(headers[0]) == 0;
    }
    
    public void handleClient(InputStream in, OutputStream out) {
    	if(isSupervisor) {
    		//create sideserver
    		ServerSocket sideServ = new ServerSocket(sidePort + connectCount);
    		sideServers.add(sideServ);
    		Thread sideServTh = new SideServer(sideServ);
    		sideServTh.start();
    		writeString(in, out, headers[3] + " PORT " + (sidePort + connectCount));
    		connectCount++;
    	} else {
    		writeString(in, out, headers[3] + " SUPERVISOR_IP " + supervisorIP);
    	}
    }
    
    private class SideServer extends Thread {
    	
    	private ServerSocket ss;
    	
    	public SideServer(ServerSocket ss) {
    		this.ss = ss;
    	}
    	
    	public void run() {
    		try {
    			Socket s = null;
    			s = ss.accept();
    			//serverside handshake process
    			boolean handshaken = Networker.this.serverHandshake(s);
    			LG.writeToConsole("A connection has been made in " + s.toString());
    			
    		} catch(Exception e) {
    			e.printStackTrace();////////////
    		}
    	}
    }
    
    private class Server extends Thread {
    	
    	public Server() {
    	}
    	
    	public void run() {
    		try {
    			while(true) {
    				Socket s = null;
    				s = Networker.this.ss.accept();
    				LG.writeToConsole("[NETWORK] " + s + " is connected");
    				Thread cl = new ClientHandler(s, s.getInputStream(), s.getOutputStream());
    				cl.start();
    			}
    		} catch(Exception e) {
    			LG.writeToConsole("Server is closed");
    		}
    	}
    }
    
    public boolean serverHandshake(Socket s) {
    	InputStream in = s.getInputStream();
    	OutputStream out = s.getOutputStream();
    	String key = readString(in).substring(headers[1].length());
    	sendACK(out);
    	Crypt tmp = new Crypt(Long.parseLong(key));
    	writeArray(out, tmp.encrypt(HS));
    	//now confirm server to the client:
    	//tmp.uptKey();
    	return true;
    }
    
    public boolean clientHandshake(Socket s) {
    	InputStream in = s.getInputStream();
    	OutputStream out = s.getOutputStream();
	    long key = System.currentTimeMillis();
    	Crypt tmp = new Crypt(key);
    	writeString(in, out, headers[1] + " " + key);
    	byte[] resp = readIncomingArray(in);
    	String respStr = toString(tmp.decrypt(resp));
    	if(respStr.compareTo(HS) == 0) {
    		//server is OK, now the server will send time key encrypted with out key//////////////////////
    		
    	} else {
    		//server is not OK, terminate maybe.
    		return false;
    	}
    }

    public void initHeaders() {
    	ArrayList<String> strs = new ArrayList<String>();
    	strs.add("SYNC");//for encryption synchronization request
    	strs.add("REP");//to report about what machine is doing
    	strs.add("POST");//general directives
    	strs.add("GET");//to request
    	headers = strs.toArray(new String[0]);
    }
    
    public void initFields() {
    	ArrayList<String> fieldsArr = new ArrayList<String>();
    	fieldsArr.add("NOTIF");//notify user, write to console, followed by message
    	fieldsArr.add("SUPERVISOR_IP");//tells supervisor ip, followed by ip
    	fieldsArr.add("PORT");//port for synchronization
    	
    	fields = fieldsArr.toArray(new String[0]);
    }
    
    private class pingHostCallable implements Callable<Boolean> {
    	
    	private String host;
    	private int tout;
    	
    	public pingHostCallable(String host, int tout) {
    		this.host = host;
    		this.tout = tout;
    	}
    	
    	public Boolean call() {
    		try {
    			return InetAddress.getByName(host).isReachable(tout);
    		} catch(Exception e) {
    			LG.writeToConsole("[NETWORK] Error while looking up for " + host + ", " + e.toString());
    			e.printStackTrace();
    			return false;
    		}
    	}
    }
    
    private class Handshake extends Thread {
    	private String ip;
    	private int portId;
    	
    	public Handshake(String ip, int portId) {
    		this.ip = ip;
    		this.portId = portId;
    	}
    	
    	public void run() {
    		try {
	    		Socket s = new Socket(ip, portId);
	    		long key = System.currentTimeMillis();
	    		
	    		Crypt tmp = new Crypt(key);
	    		BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
	    		
	    		String resp = in.readLine();
	    		if(tmp.decryptToString(resp).compareTo(HS) == 0) {
	    			//successful handshake
	    		} else {
	    			//not successful
	    		}
    		} catch(Exception e) {
    			LG.writeToConsole("Error in handshake, " + e.toString());
    			e.printStackTrace();
    		}
    	}
    }
    
    public boolean supervisorCheck(String ip) {
    	try {
    		Socket s = new Socket(ip, portNumber);
    		
    	} catch(Exception e) {
    		
    	}
    }
    
    public void initSupervisor() {
    	//get active ips
    	ArrayList<String> ips = new ArrayList<String>(searchForActiveHosts());
    	for(String ip : ips) {
    		
    	}
    }
    
    public ArrayList<String> searchForActiveHosts() {
    	return searchForActiveHosts(getLocalHostSuper());
    }

    public ArrayList<String> searchForActiveHosts(String subnet) {
    	ArrayList<String> ret = new ArrayList<String>();
    	//determine the localhost ip:
    	int local = getLocalSubnet();
    	ArrayList<Callable<Boolean>> calls = new ArrayList<Callable<Boolean>>();
		for(int i = 1; i < 255; i++){
			if(i == local) continue;
	    	String host = subnet + "." + i;
	    	calls.add(new pingHostCallable(host, TIMEOUT));
		}
		try {
			ExecutorService exec = Executors.newFixedThreadPool(255);
	   		List<Future<Boolean>> futs = exec.invokeAll(calls);
	   		int curr = 1;
	   		for(int i = 0; i<futs.size(); i++) {
	   			if(futs.get(i).get()) {
	   				ret.add(subnet + "." + curr);
	   			}
	   			curr++;
	   			if(curr == local) curr++;
	   		}
	   		exec.shutdownNow();
		} catch(Exception e) {
			LG.writeToConsole("Error while searching for hosts, " + e.toString());
			e.printStackTrace();
		}
		return ret;
    }
    
    public String getLocalHostSuper() {
    	String ip = getLocalHostIP();
    	return ip.substring(0, ip.lastIndexOf("."));
    }
    
    public int getLocalSubnet() {
    	String hostIP = getLocalHostIP();
    	if(hostIP.compareTo("") == 0) return -1;
    	return Integer.parseInt(hostIP.substring(hostIP.lastIndexOf(".")+1));
    }
    
    public String getLocalHostIP() {
    	String ret = "";
    	try {
    		ret = InetAddress.getLocalHost().toString();
    		ret = ret.substring(ret.indexOf("/")+1);
    	} catch(Exception e) {
    		LG.writeToConsole("Error while determining local host's ip, " + e.toString());
    		e.printStackTrace();
    	}
    	return ret;
    }

    public boolean runningVeon(String ipAddr) {
    	Socket s = new Socket(ipAddr, portNumber);
    	
		return false;
    }

    public void updateKey() {
    	cry.uptKeySec();
    }
    
    public void updateKey(long time) {
    	cry.uptKeySec(time);
    }*/
}