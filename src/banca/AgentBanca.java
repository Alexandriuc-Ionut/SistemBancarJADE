package banca;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.*;
import jade.lang.acl.ACLMessage;
import java.io.*;
import java.nio.file.*;
import java.util.HashMap;

public class AgentBanca extends Agent {
    private HashMap<String, Double> conturi = new HashMap<>();
    private final String NUME_FISIER = "baza_date_banca.txt";

    protected void setup() {
        incarcaDatele(); // Incarcam soldul salvat anterior (Persistenta)

        System.out.println("[BANCA]: Agentul Bancar este activ.");

        // Inregistrare in DF (Cerința: Directory Facilitator)
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("serviciu-bancar");
        sd.setName("Banca-Centrala");
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
        } catch (Exception e) { e.printStackTrace(); }

        addBehaviour(new CyclicBehaviour() {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    try {
                        // Procesam doar cererile de tip REQUEST (venite de la Asistent)
                        if (msg.getPerformative() == ACLMessage.REQUEST) {
                            // Verificam daca mesajul contine textul de oprire centralizata
                            if (msg.getContent() != null && msg.getContent().equals("OFF")) {
                                System.out.println("[BANCA]: Am primit comanda de inchidere centralizata.");
                                doDelete();
                                System.exit(0);
                                return;
                            }

                            Tranzactie t = (Tranzactie) msg.getContentObject();
                            String raspuns;

                            // Logica de Business
                            if (conturi.containsKey(t.nrCont)) {
                                double soldCurent = conturi.get(t.nrCont);
                                if (soldCurent >= t.suma) {
                                    soldCurent -= t.suma;
                                    conturi.put(t.nrCont, soldCurent);
                                    salveazaDatele(); // Salvam imediat in fisier
                                    raspuns = "Succes! Sold nou: " + soldCurent + " RON";
                                    System.out.println("[BANCA]: Tranzactie aprobata pentru " + t.nrCont);
                                } else {
                                    raspuns = "Fonduri insuficiente!";
                                }
                            } else {
                                raspuns = "Cont inexistent!";
                            }

                            // TRIMITEM RASPUNSUL CATRE ATM (Cel care a initiat cererea)
                            // Folosim AID-ul atm_cluj direct sau raspundem prin asistent
                            ACLMessage reply = new ACLMessage(ACLMessage.INFORM);
                            reply.addReceiver(new AID("atm_cluj", AID.ISLOCALNAME));
                            reply.setContent(raspuns);
                            send(reply);
                        }
                    } catch (Exception e) {
                        System.err.println("[BANCA]: Eroare la procesare: " + e.getMessage());
                    }
                } else {
                    block();
                }
            }
        });
    }

    // --- METODE PENTRU PERSISTENTA (2 PCT) ---
    private void salveazaDatele() {
        try (PrintWriter out = new PrintWriter(new FileWriter(NUME_FISIER))) {
            for (String cont : conturi.keySet()) {
                out.println(cont + ":" + conturi.get(cont));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void incarcaDatele() {
        try {
            File f = new File(NUME_FISIER);
            if (!f.exists()) {
                conturi.put("RO123", 5000.0); // Cont default la prima rulare
                salveazaDatele();
                return;
            }
            for (String linie : Files.readAllLines(f.toPath())) {
                String[] parti = linie.split(":");
                conturi.put(parti[0], Double.parseDouble(parti[1]));
            }
        } catch (Exception e) {
            conturi.put("RO123", 5000.0);
        }
    }

    protected void takeDown() {
        try { DFService.deregister(this); } catch (Exception e) {}
        System.out.println("[BANCA]: Agentul se inchide.");
    }
}