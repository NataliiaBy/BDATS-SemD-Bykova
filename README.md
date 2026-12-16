# Semestralni prace D - silnicni sit

Maven projekt pro NetBeans, Java 17 nebo novejsi. Bez externich knihoven.

## Spusteni
V NetBeans otevrit tuto slozku (obsahuje pom.xml) a zvolit Run Project.
Hlavni trida je home.semd.app.PROGGRAF.
Alternativne: mvn package a java -jar target/SemD_BykovaNataliia_Maven-1.0-SNAPSHOT.jar.

## Datove struktury
ABSTGRAF<K,V,H> pouziva AbstrTable<K,Hvezda> jako BVS. Kazda hvezda
obsahuje AbstrArrayTable<K,Hrana> nad dynamickym polem. Jedna neorientovana
hrana je ulozena v obou tabulkach sousedu jako stejna instance.
Rozhrani grafu je IAbstrGraf, rozhrani tabulky na poli je IAbstrArrayTable.
BVS, obousmerny seznam, zasobnik a fronta navazuji na prace A/B.
Do sirky se pouziva AbstrFIFO, do hloubky AbstrLIFO.
Prohlidka Cely graf zahrnuje vsechny komponenty vcetne izolovanych mest.
Prohlidka s konkretnim startem zahrnuje jeho dostupnou komponentu.
Poradi sousedu je poradi v tabulce. Setridit sousedy zapne binarni hledani.
Po vlozeni polozky narusujici poradi se opet pouzije sekvencni hledani.

## Soubor sit.csv
UTF-8, oddelovac strednik. Prazdne radky a radky zacinajici # jsou ignorovany.
MESTO;jmeno;pocetObyvatel
SILNICE;mestoOd;mestoDo;cislo;trida

Tridy: DALNICE, I_TRIDA, II_TRIDA, III_TRIDA.
Komunikace mohou v souboru predchazet mestum. Jmena nesmi obsahovat strednik
ani novy radek. Jmena mest se porovnavaji bez ohledu na velikost pismen.
Cislo komunikace se muze opakovat na ruznych usecich. Smycky a druha hrana
mezi stejnou dvojici mest se odmitaji. Odebrani mesta odebere i incidentni hrany.
Nacteni nahradi sit az po uspesnem overeni celeho souboru a potvrzeni.
Ulozit sit uklada znovu nacitatelne CSV. Ulozit vystup uklada text z panelu Vystup.
Prilozeny graf a tlacitko Ukazkovy graf obsahuji ilustracni data.

Zadani PDF neobsahovalo konkretni nakresleny graf. Aplikace umoznuje zadat
libovolny jednoduchy neorientovany graf rucne nebo souborem.
