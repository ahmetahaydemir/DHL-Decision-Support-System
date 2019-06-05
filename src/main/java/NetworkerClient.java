/**
 * @(#)NetworkerClient.java
 *
 *
 * @ST
 * @version 1.00 2019/5/19
 */
import io.jenetics.Gene;
import sun.nio.ch.Net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class NetworkerClient {

    int port, processorsToBeUsed, serverControlPort, lengthBytes;
    ServerSocket ss;
    final int TIMEOUT = 5000;
    String workingDir, lnd, confDir;
    ArrayList<String> openIPs;
    String selfIP, supervisorIP, HS;
    Crypt cry;
    Socket socketToServerControl;

    public NetworkerClient(String workingDir, String confDir) {
        this(workingDir, confDir, 2905, new Networker().portNumber);
    }

    public NetworkerClient(String workingDir, String confDir, int port, int serverControlPort) {
        this.workingDir = workingDir;
        this.confDir = confDir;
        this.port = port;
        this.serverControlPort = serverControlPort;
        processorsToBeUsed = Runtime.getRuntime().availableProcessors();
        cry = new Crypt();
        //HS: (handshake word)
        HS = new Networker().HS;
        lengthBytes = new Networker().lengthBytes;
        lnd = new Networker().lnd;
        try {
            selfIP = InetAddress.getLocalHost().getHostAddress();
            startWorking();
        } catch (UnknownHostException e) {
            //the computer isn't connected to a network, initiate testing method:
            System.out.println("Will wait for network...");
            Thread th = new Thread(() -> waitForNetwork());
            th.start();
        }
    }

    public void updateProcessorsToBeUsed(int processorsToBeUsed) {
        //call this method to override default number of processors.
        this.processorsToBeUsed = processorsToBeUsed;
    }

    public void waitForNetwork() {
        //this should be called on a separate thread
        try {
            Thread.sleep(TIMEOUT);
            selfIP = InetAddress.getLocalHost().getHostAddress();
            startWorking();
        } catch (UnknownHostException e) {
            waitForNetwork();
        } catch (InterruptedException e) {
            //program is closed, do nothing
        }
    }

    public String solveForOrders(MainModel mainModel, ArrayList<Order> ords, int clusterType) {
        System.out.println("Solving the cluster: " + clusterType + ", for orders: ");
        for(Order o : ords) System.out.println(o.toString());
        double ret;
        if(clusterType != 0) ret = GeneticsSolve.xdcCluster(mainModel, ords, clusterType-1, processorsToBeUsed);
        else ret = GeneticsSolve.trCluster(mainModel, ords, processorsToBeUsed);
        System.out.println("Found Cost: " + ret);
        return ret + "";
    }

    public void startWorking() {
        try {
            if(!ss.isClosed()) ss.close();
            //open up the port to accept ftp requests:
            ss = new ServerSocket(port);
            //get the available ip's in the network:
            openIPs = searchForActiveHosts(selfIP);
            //try to connect with each one
            for(int i = 0; i<openIPs.size(); i++) {
                //handshake with each, until a supervisor is found:
                if(handShake(openIPs.get(i))){
                    supervisorIP = openIPs.get(i);
                    //synchronization and solving stuff is handled in doWork:
                    doWork();
                }
            }
            //if no supervisor is found or one is offline, wait for timeout and look for it again, until program is closed.
            Thread.sleep(TIMEOUT);
            startWorking();
        } catch(Exception e) {
        }

    }

    private void doWork() {
        try {
            while(true) {
                //read input:
                String[] input = tools.readLine(socketToServerControl, cry).split(" ");
                System.out.println("Incoming command: " + Arrays.toString(input));
                //perform commands according to input::
                if(input[0].compareTo("GETPORT") == 0) {
                    //ftp port is asked, send it:
                    tools.println(socketToServerControl, port + "", cry);
                } else if(input[0].compareTo("FILE") == 0) {
                    //incoming file, handling this might prove to be difficult :(
                    boolean ch = tools.handleIncomingFile(getSocketFromFTP(), cry, lengthBytes, input);
                    if(ch) tools.println(socketToServerControl, "200", cry);
                    else tools.println(socketToServerControl, "400", cry);
                } else if(input[0].compareTo("GETLASTMODIFIED") == 0) {
                    //networker will not ever send this, but be ready just in case
                    long lm = tools.getLastModifiedDate(tools.stringToURI(input[1]));
                    tools.println(socketToServerControl, lm + "", cry);
                } else if(input[0].compareTo("SOLVE") == 0) {
                    //this is where the fun begins
                    tools.println(socketToServerControl, handleSolveRequest(input), cry);
                }
            }
        } catch(Exception e) {
            //in case of server closing connection to us
            System.out.println("Server " + socketToServerControl.getInetAddress().getHostAddress() + " is disconnected");
        }
    }

    private String handleSolveRequest(String[] input) {
        //cluster index:
        int clIndex = Integer.parseInt(input[1]);
        //build mainModel:
        MainModel mainModel = new util().buildMainModel(confDir);
        //order indecies:
        int[] indecies = new int[input.length -2];
        for(int i = 2; i<input.length; i++) indecies[i-2] = Integer.parseInt(input[i]);
        //filter orders:
        ArrayList<Order> toBeSolved = tools.pickByOrderIndex(mainModel, indecies);
        //return the solved value::
        return solveForOrders(mainModel, toBeSolved, clIndex);
    }

    private Socket getSocketFromFTP() {
        try {
            return ss.accept();
        } catch (IOException e) {
            System.out.println("Could not accept connection to ftp port");
        }
        return null;
    }

    private boolean handShake(String ip) {
        //the socket to connect to server's control socket:
        try {
            Socket s = new Socket(InetAddress.getByName(ip), serverControlPort);
            //receive the key unencrypted:
            int key = Integer.parseInt(tools.readLine(s));
            cry.uptKeySec(key);
            //encrypt the HS:
            String encryptedHS = cry.encryptToString(HS);
            //send it:
            tools.println(s, encryptedHS);
            //it should ACK us now:
            String resp = tools.readLine(s, cry);
            if(resp.compareTo("NAK") != 0) {
                //ACKED, try to decode..
                System.out.println(ip + " responded with " + resp + ", decoding...");
                String decoded = cry.decryptToString(resp);
                System.out.println(decoded);
                socketToServerControl = s;
                if(decoded.compareTo("ACK") == 0) return true;
            }
        } catch (UnknownHostException e) {
            //ip was bad:
            System.out.println("Could not resolve host for ip: " + ip);
        } catch (IOException e) {
            //why would it throw this?
            System.out.println("IOException for ip: " + ip);
        }
        return false;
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
                return false;
            }
        }
    }
}