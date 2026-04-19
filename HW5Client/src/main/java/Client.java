import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.util.function.Consumer;



public class Client extends Thread{

	
	Socket socketClient;
	
	ObjectOutputStream out;
	ObjectInputStream in;
	String username;
	boolean validUser = false;
	
	private final Consumer<Serializable> callback;
	
	Client(Consumer<Serializable> call){
	
		callback = call;
	}

	public void attemptUsername(String tempUser) throws IOException, ClassNotFoundException {


		System.out.println(tempUser);
		send(tempUser);
		Message valid = (Message) in.readObject();
		System.out.println(valid.getMessage());


		boolean validName = valid.getMessage().equals("valid");

		if(validName) { username = tempUser; }
	}
	
	public void run() {
		
		try {
		socketClient= new Socket("127.0.0.1",5555);
	    out = new ObjectOutputStream(socketClient.getOutputStream());
	    in = new ObjectInputStream(socketClient.getInputStream());
	    socketClient.setTcpNoDelay(true);
		}
		catch(Exception ignored) {}

		while(!validUser) {}


        while(true) {
			 
			try {
			Message message = (Message) in.readObject();
			callback.accept(message);
			}
			catch(Exception e) {}
		}
	
    }
	
	public void send(String data) {

		Message newMessage = new Message(username, "server", data);
		try {
			out.writeObject(newMessage);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}


}
