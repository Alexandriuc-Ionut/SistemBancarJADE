package banca;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import javax.swing.*;
import java.awt.*;

public class AgentATM extends Agent {
    private JFrame frame;

    protected void setup() {
        // 1. Creare GUI (Cerința: Minim 1 agent JADE cu GUI)
        frame = new JFrame("Interfata ATM - " + getLocalName());
        frame.setLayout(new GridLayout(3, 1, 10, 10));

        JButton btnRetragere = new JButton("Retrage 100 RON (Cont RO123)");
        JButton btnInchidere = new JButton("Inchidere Sistem (Centralizat)");
        JLabel lblStatus = new JLabel("Status: Gata de utilizare", SwingConstants.CENTER);
        lblStatus.setForeground(Color.BLUE);

        frame.add(btnRetragere);
        frame.add(btnInchidere);
        frame.add(lblStatus);

        frame.setSize(400, 250);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // 2. Comportament pentru primirea răspunsurilor (Actualizare Status)
        addBehaviour(new CyclicBehaviour() {
            public void action() {
                ACLMessage reply = receive();
                if (reply != null) {
                    // Dacă primim confirmare de la Bancă
                    if (reply.getPerformative() == ACLMessage.INFORM) {
                        lblStatus.setText("<html><center>Status: " + reply.getContent() + "</center></html>");
                        JOptionPane.showMessageDialog(frame, reply.getContent(), "Notificare Banca", JOptionPane.INFORMATION_MESSAGE);
                    }
                    // Dacă primim eroare de validare de la Asistent (Pydantic style)
                    else if (reply.getPerformative() == ACLMessage.NOT_UNDERSTOOD) {
                        lblStatus.setText("Status: Eroare Validare!");
                        JOptionPane.showMessageDialog(frame, reply.getContent(), "Eroare Validator", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    block();
                }
            }
        });

        // 3. Acțiune Retragere: Trimite obiectul Tranzactie către ASISTENT
        btnRetragere.addActionListener(e -> {
            try {
                // Creăm obiectul (Simulăm structura riguroasă cerută de Agentul Asistent)
                Tranzactie t = new Tranzactie("RO123", "1234", 100.0, "DEBIT");

                ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
                msg.addReceiver(new AID("asistent", AID.ISLOCALNAME));
                msg.setContentObject(t);
                send(msg);

                lblStatus.setText("Status: Se valideaza tranzactia...");
                System.out.println("[ATM]: Cerere trimisa catre Asistent.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // 4. Acțiune Închidere Centralizată (Cerința: Închidere ecosistem)
        btnInchidere.addActionListener(e -> {
            ACLMessage stopMsg = new ACLMessage(ACLMessage.REQUEST); // Modificat din PROPAGATE in REQUEST
            stopMsg.addReceiver(new AID("banca_centrala", AID.ISLOCALNAME));
            stopMsg.setContent("OFF");
            send(stopMsg);
            lblStatus.setText("Status: Comanda de oprire trimisa...");
            System.out.println("[ATM]: Comanda de oprire transmisa Bancii.");
        });
    }

    protected void takeDown() {
        if (frame != null) frame.dispose();
        System.out.println("Agent ATM " + getLocalName() + " terminat.");
    }
}