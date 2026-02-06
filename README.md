**Hvorfor må der ikke ligge sql i controlleren?**
For at holde det separat fra UI.
Dette kunne f.eks. være fordi det gør det nemmere at udskifte UI laget med et andet, uden at skulle forholde sig til sql der ligger i backend.

**Hvor ligger validering og hvorfor?**
Business-logik og dermed validering ligger i service for at holde det separat fra de andre dele af programmet.
Hver del har sit ansvarsområde som det forholder sig til, da det gør vedligeholdelse og udvidelse af programmet langt nemmere.
Dette er både fordi de forskellige dele dermed kan udskiftes nemmere og at man altid ved hvor man skal kigge/ændre forskellige områder af programmet.

**Hvad er fordelen ved repository interfaces?**
Interfaces opbygger en kontrakt, sådan at man kan sikre sig at de givne metoder er til stede.
Derudover kunne måden eller databasen programmet har kontakt med ændre sig, men stadig have behov for de samme metoder.

**Nævn to eksempler på SRP fra jeres kode?**
Vi har opdelt Repository til at have én for hver tabel.
Vi har gjort et forsøg med at opdele Controllere i UI.

**Hvad er fordelen ved preparedstatement?**
Det forhindrer injection-angreb, hvor hackere kan indsende deres egne SQL-kommandoer.
