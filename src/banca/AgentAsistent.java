package banca;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.UnreadableException;

public class AgentAsistent extends Agent {
    protected void setup() {
        System.out.println("==============================================");
        System.out.println("[ASISTENT]: Agentul de validare Pydantic este ACTIV.");
        System.out.println("==============================================");

        addBehaviour(new CyclicBehaviour() {
            public void action() {
                // Primim orice mesaj
                ACLMessage msg = receive();

                if (msg != null) {
                    // FILTRU: Procesăm DOAR mesajele de tip REQUEST care vin de la ATM
                    // Ignorăm mesajele de tip INFORM sau cele care nu sunt obiecte
                    if (msg.getPerformative() == ACLMessage.REQUEST) {
                        try {
                            Object obj = msg.getContentObject();

                            if (obj instanceof Tranzactie) {
                                Tranzactie t = (Tranzactie) obj;
                                System.out.println("\n[ASISTENT]: Verific date tranzactie pentru: " + t.nrCont);

                                if (validareSimulataPydantic(t)) {
                                    System.out.println("[ASISTENT]: [OK] Validare tip Pydantic reusita.");

                                    // Redirectionam catre banca
                                    ACLMessage forward = new ACLMessage(ACLMessage.REQUEST);
                                    forward.addReceiver(new jade.core.AID("banca_centrala", jade.core.AID.ISLOCALNAME));
                                    forward.setContentObject(t);
                                    send(forward);
                                } else {
                                    System.out.println("[ASISTENT]: [ESEC] Datele nu respecta constrangerile!");
                                    trimiteEroare(msg, "PIN invalid (trebuie 4 cifre) sau suma negativa.");
                                }
                            }
                        } catch (UnreadableException e) {
                            // Daca mesajul e REQUEST dar nu e obiectul asteptat
                            System.err.println("[ASISTENT]: Eroare la decodarea obiectului primis.");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        // Daca primim un INFORM (de la banca) sau altceva, il ignoram sau il printam scurt
                        if (msg.getPerformative() == ACLMessage.INFORM) {
                            System.out.println("[ASISTENT]: Am observat un mesaj de confirmare in retea.");
                        }
                    }
                } else {
                    block();
                }
            }

            private void trimiteEroare(ACLMessage original, String motiv) {
                ACLMessage reply = original.createReply();
                reply.setPerformative(ACLMessage.NOT_UNDERSTOOD);
                reply.setContent("EROARE VALIDARE: " + motiv);
                send(reply);
            }
        });
    }

    private boolean validareSimulataPydantic(Tranzactie t) {
        // Logica de validare stricta (Pydantic-like)
        boolean pinOk = t.pin != null && t.pin.matches("\\d{4}");
        boolean sumaOk = t.suma > 0;
        boolean contOk = t.nrCont != null && !t.nrCont.isEmpty();
        return pinOk && sumaOk && contOk;
    }
}