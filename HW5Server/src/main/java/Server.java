import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.scene.control.ListView;
/*
 * Clicker: A: I really get it    B: No idea what you are talking about
 * C: kind of following
 */

public class Server{

	int count = 1;	
	ArrayList<ClientThread> clients = new ArrayList<ClientThread>();
	TheServer server;
	private Consumer<Serializable> callback;
	
	
	Server(Consumer<Serializable> call){
	
		callback = call;
		server = new TheServer();
		server.start();
	}
	
	
	public class TheServer extends Thread{
		
		public void run() {
		
			try(ServerSocket mysocket = new ServerSocket(5555);){
		    System.out.println("Server is waiting for a client!");
		  
			
		    while(true) {
		
				ClientThread c = new ClientThread(mysocket.accept(), count);
				callback.accept("client has connected to server: " + "client #" + count);
				clients.add(c);
				c.start();
				
				count++;
				
			    }
			}//end of try
				catch(Exception e) {
					callback.accept("Server socket did not launch");
				}
			}//end of while
		}
	

		class ClientThread extends Thread{
			
		
			Socket connection;
			int count;
			String username;
			ObjectInputStream in;
			ObjectOutputStream out;
			
			ClientThread(Socket s, int count){
				this.connection = s;
				this.count = count;	
			}
			
			public void updateClients(String message) {
				Message newMessage = new Message(message);
				for(int i = 0; i < clients.size(); i++) {
					ClientThread t = clients.get(i);
					try {
					 t.out.writeObject(newMessage);
					}
					catch(Exception e) {}
				}
			}

			public void send(String data) {
				Message newMessage = new Message("server", username, data);
				try {
					out.writeObject(newMessage);
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}

			public boolean promptUsername() {
				try {
					//Take in username
					Message temp = (Message) in.readObject();

					String tempUser = temp.getMessage();

					if(tempUser.isBlank()) { return false; }

					//If username isn't used, return true. Else return false
					for(ClientThread client : clients) {
						if(tempUser.equals(client.username)) {
							send("invalid");
							return false;
						}
					}
					username = tempUser;
					send("valid");
					return true;
				}
				catch(Exception e) {}
				return false;
			}
			
			public void run(){
					
				try {
					out = new ObjectOutputStream(connection.getOutputStream());
					in = new ObjectInputStream(connection.getInputStream());

					connection.setTcpNoDelay(true);	
				}
				catch(Exception e) {
					System.out.println("Streams not open");
				}

				boolean validUser = false;
				while(!validUser) {
					validUser = promptUsername();
				}

				System.out.println(username);



                updateClients("new client on server: " + username);
					
				 while(true) {
					    try {
					    	Message data = (Message) in.readObject();
					    	callback.accept(username + " sent: " + data);
					    	updateClients(username + " said: "+data);
					    	
					    	}
					    catch(Exception e) {updateClients("Client #"+count+" has left the server!");
					    	clients.remove(this);
					    	break;
					    }
					}
				}//end of run
			
			
		}//end of client thread
}


	
	

	
