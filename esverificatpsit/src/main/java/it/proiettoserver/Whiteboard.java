package it.proiettoserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Whiteboard extends Thread{
        Socket socket;
        private BufferedReader in;
        private PrintWriter out;


    public Whiteboard(Socket s) throws IOException{
        socket = s;
         in = new BufferedReader(new java.io.InputStreamReader(socket.getInputStream()));
         out = new PrintWriter(socket.getOutputStream(), true);
    }

    static List<Messaggio> lavagna = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void run(){
        String[] login ={"",""};
        out.println("WELCOME");
        while (!login[0].equals("LOGIN")||login.length!=2 || login[1].isBlank()) {
            try {
                String linea = in.readLine();           
                login = linea.split(" ", 2);  
            } catch (Exception e) {
                
            }
            if (!login[0].equals("LOGIN")||login.length!=2 || login[1].isBlank()) {
               out.println("ERR LOGINREQUIRED");
            
            }
        }
        out.println("OK");
        String[] command ={"",""};
        while (!command[0].equals("QUIT")||command.length!=2 || command[1].isBlank()) {
            try {
                String linea = in.readLine();       
                command = linea.split(" ", 2);   
                if (command[0].equals("QUIT")) {
                    out.println("BYE");
                    socket.close();
                    return;
                }
                if ((command[0].equals("LIST") && command.length !=1)||(!command[0].equals("LIST") && command.length !=2)) {
                    out.println("ERR SYNTAX");
                }else{
                    String result;
                    switch (command[0]) {
                        case "ADD":
                            result = addText(login[1],command[1]);
                            break;
                        case "LIST":
                            result = showList();
                            break;
                        case "DEL":
                            result=deleteById(command[1],login[1]);
                            break;
                        default:
                            result = "ERR UNKNOWNCMD";
                            break;
                    }
                    out.println(result);
                }
            } catch (Exception e) {

            }
        }
    }

    private String addText(String author, String message){
        if (message.isBlank()) {
            return "ERR SYNTAX";
        }
        lavagna.add(new Messaggio(author, message));
        return "OK ADDED "+lavagna.get(lavagna.size()-1).getId();
    }

    private String showList(){
        if (lavagna.isEmpty()) {
            return "BOARD:\nEND";
        }
        String result = "BOARD:";
        for (Messaggio messaggio : lavagna) {
            result+="\n["+messaggio.getId()+"] "+messaggio.getAutore()+": "+messaggio.getTesto();
        }
        result+="\nEND";
        return result;
    }

    private String deleteById(String id, String author){
        int idToFind;
        try {
            idToFind = Integer.parseInt(id);
        } catch (NumberFormatException e) {
            return "ERR SYNTAX";
        }
        if (id.isBlank()|| idToFind > lavagna.size()-1 || idToFind<0){
            return "ERR SYNTAX";
        }
        if(lavagna.get(idToFind).getAutore()!=author){
            return "ERR PERMISSION";
        }
        lavagna.remove(idToFind);
        return "OK DELETED";
    }

}
