
import java.io.IOException;
import java.util.HashMap;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

//TODO: USERNAME LIST, GAME LIST (for this user), CHECKERS GUI

public class GuiClient extends Application{

	
	TextField c1;
	Button b1;
	HashMap<String, Scene> sceneMap;
	VBox clientBox;
	Client clientConnection;
	
	ListView<String> listItems2;
	
	
	public static void main(String[] args) {
		launch(args);
	}

	@Override
	public void start(Stage primaryStage) throws Exception {
		clientConnection = new Client(data->{
			Platform.runLater(()->{
				listItems2.getItems().add(data.toString());
			});
		});
							
		clientConnection.start();

		listItems2 = new ListView<String>();
		
		c1 = new TextField();
		b1 = new Button("Send");
		b1.setOnAction(e->{
			clientConnection.send(c1.getText());
			c1.clear();
		});
		
		sceneMap = new HashMap<String, Scene>();

		sceneMap.put("client",  createClientGui());
		sceneMap.put("username", usernameSelectGui(primaryStage));
		
		primaryStage.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent t) {
                Platform.exit();
                System.exit(0);
            }
        });


		primaryStage.setScene(sceneMap.get("username"));
		primaryStage.setTitle("Checkers Client");
		primaryStage.show();
		
	}
	

	
	public Scene createClientGui() {
		
		clientBox = new VBox(10, c1,b1,listItems2);
		clientBox.setStyle("-fx-background-color: blue;"+"-fx-font-family: 'serif';");
		return new Scene(clientBox, 850, 850);
		
	}

	public Scene usernameSelectGui(Stage stage) {

		TextField usernameField = new TextField();
		Button submitUsername = new Button("Submit Usernamew");
		VBox usernameBox = new VBox(new Text("Enter username here!"), usernameField, submitUsername);
		usernameBox.setStyle("-fx-background-color: grey;"+"-fx-font-family: 'serif';");

		submitUsername.setOnAction(e-> {

            try {
                clientConnection.attemptUsername(usernameField.getText());
				usernameField.clear();
            } catch (Exception ex) {
			}



			if(clientConnection.username != null) {
				stage.setScene(sceneMap.get("client"));
			}
			else {
				//TODO invalid username feedback
			}
		});
		return new Scene(usernameBox, 400, 300);
	}

}
