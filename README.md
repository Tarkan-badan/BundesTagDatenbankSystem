# Übung 3 Tarkan Badan

Die generelle Verwendung geht nur durch das UNI-VPN

Abgeordnete und Reden werden aus einer JSON Datei gelesen.
Speichert diese in MongoDB und erlaubt es diese einzusehen oder in
eine statische HTML einzusehen.

## Packages
Wir haben folgende Packages:
data: Interfaces von Abgeordneten und Reden

### datafile:
Implementierung dieser wenn JSON die Quelle ist.

### datamongodb:
Implementierung dieser wenn MONGODB die Quelle ist.

### database:
Factory die es uns erlaubt alles zu generieren aus der JSON Datei in einem durchlauf und 
MongoDBConnector welche die Verbindung zu MONGODB hält

### menu:
Das Konsolenmenü

### export:
Dessen Interface und der Htmlexporter und HtmlService

### exceptions:
Aufgaben spezifische Exceptions

## Einrichtung
mdb_speeches.json muss nach data/ gelegt werden ausserhalb von src. Im repository war sie zu groß.

Die config.example.properties sind nur dummies diese muss config.properties heißen und ausgefüllt werden

## Relevante Begriffe
mongodb.host, mongodb.port -> Datenbankserver

mongodb.database -> eigene Datenbank

mongodb.username, mongodb.password -> Zugangsdaten

mongodb.authSource -> Authentifizierungsdatenbank

input.default -> Pfad für JSON

output.default -> Ordner für HTML Export


## Menü
1.) Daten importieren - JSON Datei wird eingelesen und in die Datenbank gespeichert.
2.) Abgeordnete auflisten wird nach Fraktion und dann nach Anzahl gefiltert
3.) HTML exportieren erzeugt eine HTML aber öffnet diese nicht direkt.
4.) Beenden

## Designentscheidungen wegen Aufgabenstellung

1.) Zwei Implementierungen von einem Interface _File_Impl und _MongoFB_Impl 
2.) De(Serialisierung) toDocument() ist im interface klar deklariert. Es existieren keine Setter
3.) Factory einzieger Zugroiffspunkt um Objekte zu definieren
4.) Keine Duplikate
5.) Anfragen kommen nur in MongoDB
6.) Fraktion = Partei nach Absprache mit Tutor
7.) Das erzeugen einer statischen HTML
8.) Eigen Exceptions generieren.