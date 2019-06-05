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

    int port, processorsToBeUsed, serverControlPort;
    ServerSocket ss;
    final int TIMEOUT = 5000;
    String workingDir;
    ArrayList<String> openIPs;
    String selfIP, supervisorIP, HS;
    Crypt cry;
    Socket socketToServerControl;

    public NetworkerClient(String workingDir) {
        this(workingDir, 2905, new Networker().portNumber);
    }

    public NetworkerClient(String workingDir, int port, int serverControlPort) {
        this.workingDir = workingDir;
        this.port = port;
        this.serverControlPort = serverControlPort;
        processorsToBeUsed = Runtime.getRuntime().availableProcessors();
        cry = new Crypt();
        //HS: (handshake word)
        HS = new Networker().HS;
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

    public double solveForOrders(MainModel mainModel, ArrayList<Order> ords, int clusterType) {
        System.out.println("Solving the cluster: " + clusterType + ", for orders: ");
        for(Order o : ords) System.out.println(o.toString());
        double ret;
        if(clusterType != 0) ret = GeneticsSolve.xdcCluster(mainModel, ords, clusterType-1, processorsToBeUsed);
        else ret = GeneticsSolve.trCluster(mainModel, ords, processorsToBeUsed);
        System.out.println("Found Cost: " + ret);
        return ret;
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
                String input = tools.readLine(socketToServerControl);
                //perform commands according to input::

            }
        } catch(Exception e) {
            //in case of server closing connection to us
            System.out.println("Server " + socketToServerControl.getInetAddress().getHostAddress() + " is disconnected");
        }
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
            String resp = tools.readLine(s);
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