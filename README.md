🏦 Sistem Bancar Multi-Agent (JADE)

Acest proiect reprezintă o simulare a unui sistem bancar descentralizat, dezvoltat folosind platforma JADE (Java Agent Development Framework). Sistemul utilizează agenți inteligenți pentru a gestiona tranzacțiile ATM, validarea datelor și persistența soldurilor.
📝 Descrierea Problemei

Obiectivul este crearea unui ecosistem de agenți capabili să colaboreze pentru procesarea unei retrageri de numerar:

    Agent ATM: Oferă interfața grafică (GUI) pentru utilizator.

    Agent Asistent (Validator): Acționează ca un middleware de tip "Pydantic", verificând integritatea datelor (format PIN, sumă pozitivă).

    Agent Bancă: Gestionează baza de date, verifică fondurile și asigură persistența datelor pe disc.

🛠️ Instalare și Configurare
1. Precerințe

    Java JDK 8 sau mai nou.

    IntelliJ IDEA (recomandat).

    Biblioteca JADE (jade.jar) adăugată la dependințele proiectului.

2. Configurare Proiect

    Clonați repository-ul.

    Deschideți proiectul în IntelliJ.

    Adăugați librăriile JADE în: File -> Project Structure -> Libraries.

    Creați pachetul banca și introduceți clasele: AgentATM, AgentAsistent, AgentBanca și Tranzactie.

🚀 Lansare în Execuție

Pentru a porni întregul sistem, configurați o clasă de tip Application în IntelliJ cu următoarele setări:

    Main class: jade.Boot

    Program arguments: -gui asistent:banca.AgentAsistent;atm_cluj:banca.AgentATM;banca_centrala:banca.AgentBanca.

📊 Funcționalități Demonstrate
A. Protocolul de Comunicare

Sistemul utilizează mesaje de tip ACL (Agent Communication Language). Fluxul este:

    ATM sends REQUEST -> Asistent sends REQUEST -> Bancă sends INFORM -> ATM.

![Sniffer Protocol](Captură de ecran 2026-01-11 211628.png)

Figura 1: Diagrama de secvență capturată cu agentul Sniffer.
B. Descoperirea Serviciilor (DF)

Banca își înregistrează serviciul de procesare în Directory Facilitator, permițând ATM-ului să o găsească dinamic.

![DF Gui](Captură de ecran 2026-01-11 212058.png)

Figura 2: Înregistrarea serviciului bancar în paginile galbene JADE.
C. Persistența și Validarea

Sistemul salvează soldul într-un fișier .txt după fiecare tranzacție, asigurând că datele nu se pierd la repornire.

Figura 3: Interfața ATM, succesul validării în consolă și fișierul de bază de date sincronizat.
🛑 Închidere Centralizată

Aplicația permite oprirea tuturor agenților și a platformei JADE prin apăsarea butonului "Inchidere Sistem (Centralizat)" din GUI-ul ATM-ului.
