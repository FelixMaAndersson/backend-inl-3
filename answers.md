## 1. Förklara syftet med MainController i applikationen.

MainController förstår jag det som är en controller (C:et i MVC) som hanterar anrop från användare och samordnar M:et i MVC med V:et (model och view). Model är helt enkelt data som ska “överlämnas” till vyn och som vanligt är det vår controller som gör denna “överlämning”. MainController tolkar jag, i detta fall, som en controller som inte är bunden till en specifik domän, utan har, som sagt, en samordnande control-roll som hanterar användarens förfrågningar.

## 2. Förklara också vad som händer när användaren skickar formuläret för att kontrollera en plats.

Det görs ett post-anrop till /checkAvaliability som controllern MainController har hand om. @ModelAtribute binder det vi fått in till en bean (som i detta fallet är CheckAvailabilityBackingBean). Där i beanen finns värden som controllern använder (rad och platsnummer) för att anropa find()-metoden i TheaterService. Ifall platsen från anropet inte finns returneras null (tack vare det lilla ? på Seat), användaren får svaret att det inte finns någon sådan plats. Finns platsen? Ja, då går vi vidare till BookingService för att kolla om platsen är ledig. Resultatet sparas i beanens result-egenskap och görs tillgänglig för vyn genom Model. Controllern returnerar seatBooking-vyn och thymeleaf genererar sajten så användaren får sitt svar.

## 3. Vilka fördelar kan Kotlin erbjuda jämfört med Java när man utvecklar en Spring Boot-applikation?
En megastor fördel är den samma som i c# - null-hanteringen. Det är redan null-säkert och sen skriver du uttryckligen att du vill tillåta null. Toppen! Du vill ju verkligen kunna ha null ibland och inte lämna det till  (exempelvis) testaren att klura ut hur det ska se ut.

Givetvis är det också megamäktigt att du kan byta från int till char och göra ranges. WOW!! I projektet gör det ju att vi kan arbeta med radernas faktiska “namn” och fortfarande iterera över dem och jämföra som om de vore heltal. Mind blown!

Sen är det kanske inte det största som hänt världen, men domän-klassen är ju snuskigt liten. Visst, man trycker ju bara på lite knappar, så är det löst i Java, men ändå. Skönt att slippa ha massa rader kod.

Det är dock ett tveeggat svärd för en kontrollperson som mig, då man förlorar kontroll när språket löser så himla mycket för en. Jag blir lite stressad av att ännu mer kod döljs för mig.

## 4. Förbättra find()-funktionen

Vad har vi för problem i find()-funktionen? Ja, du får ju exempelvis ett NoSuchElementException kastat i ansiktet, men med ett enkelt litet ? efter Seat och en if-sats i MainController och du har löst dina problem.
I detta fall är null något vi vill ha, då vi aldrig kan garantera att en användare inte försöker komma åt värden som inte finns.


````kotlin
fun find(row: Char, num: Int): Seat? {
	return hiddenSeats.find { seat ->
		seat.row == row && seat.num == num
	}
}
````

Så istället hanterar vi det med en if-sats som säger att nähä du, den platsen finns inte, men inte kraschar vi för det!:

````kotlin

val selectedSeat = theaterService.find(
	bean.selectedSeatRow,
	bean.selectedSeatNum
)
bean.result = if (selectedSeat == null) {
	"Seat not found"
} else {
	val available = bookingService.isSeatFree(selectedSeat)
	"Seat $selectedSeat is ${
	if (available) "available" else "booked"
	}"
}
`````

Alla metoder som anropar find() och förväntar sig ett seat behöver hanteras. I exemplet här ovan från vår MainController kan vi inte skicka vidare till isSeatFree om vi inte har ett objekt, därför behöver vi stoppa innan vi kommit dit och bara skicka vidare ifall vi faktiskt har ett objekt.

Jag vill dock braska för att jag inte exakt vet hur den ursprungliga metoden såg ut, för jag skrev metoden nullable från början (missade i dina instruktioner i workshoppen, men känner absolut att jag fått med mig förståelsen för null-hantering och värdet av null osv trots att jag skrev den nullable från början).

## 5. Förklara rollen av Seat-entiteten och SeatRepository i applikationen.

Nu är vi tillbaks i den goa världen av skiktad arkitektur! Entity är domänobjektet som representerar en sittplats i teatern. Repository är lagret som kommunicerar med databasen. Lagret som tar aplikationens logik och översätter till databaslogik kan man typ säga. När vi ärver från JpaRepository får vi mängder med metoder som vi magiskt kan använda oss av. Exemplet som här följer.

Hibernate då? Jamen det är en del av magin! Hibernate mappar objekt mot databasmodellen, “skriver” sql-frågor, tolkar sql-svar som aplikationen kan förstå. Skriver vi seatRepository.findAll() så gör hibernate så  att databasen får SELECT * FROM seat; och gör så att svaret blir hanterbart för aplikationen. Riktigt snyggt!

## 6. Hur fungerar nullsäkerhet i Kotlin? 

Nullable är helt enkelt att ett värde helt kan saknas och non-nullable att ett värde måste finnas.

````kotlin
val id: Long? = null, //nullable
val row: Char, //non-nullable
`````

Man kan tänka på när man fyller i sina kontaktuppgifter när man, exempelvis, ska beställa en vara. Då märker man att vissa fält måste fyllas i (non-nullable) och andra inte (nullable) (givetvis behöver detta inte helt överlappa helt, frontend kan ha bestämt att en kund måste fylla i ett fält som backend satt som nullable). Det är jättabra om vissa fält är nullable, exempelvis en varas hyllplan tänker jag kan vara bra om den är nullable, då man kanske köper in varan innan man har placerat den. Vi måste ha varan i vår databas, men hyllplanet måste få lov att vara tomt.

ID:t behöver (behöver och behöver, vi kan sätta ett initialt värde som är 0, men varför krångla till det?) vara nullable av samma anledning som varan jag pratade om här ovan. Då värdet genereras av databasen (rad 2 i exemplet här under) så måste Id vara nullable. Hur skulle vi annars kunna skapa en ny sittplats? Då hade vi tvingats att skicka med ett id när vi skapade objektet.

````kotlin
@field:Id
@field:GeneratedValue(strategy = GenerationType.IDENTITY)
val id: Long? = null
````

En enkel if-sats hanterar null fint, ex:

````kotlin
bean.result = if (selectedSeat == null) {
	"Seat not found"
} else {
	val available = bookingService.isSeatFree(selectedSeat)
	"Seat $selectedSeat is ${
	if (available) "available" else "booked"
	}"
}
````

## 7. Vad gör funktionen createInitialData() i MainController?

createInitialData() är en enkel metod, där vi hämtar alla sittplatser från vårt service-lager och lagrar i vår ‘val seats’. Sedan sätter in dem i vår repository-metod vi fått av JpaRepository saveAll(). Hibernate vet hur man omvandlar applikationens sätt att säga att här har vi alla seats till en SQL-fråga som ser typ ut såhär (detta görs för varje sittplats):

````MySQL
INSERT INTO seats (kolumnnamn)
VALUES (värden)
````

Det sista vi gör är att vi anropar homePage(model) och skickar vidare samma Model-objekt. homePage() skapar en ny CheckAvailabilityBackingBean som läggs till i modellen och returnerar sedan vynamnet seatBooking. Vi har alltså persistat alla platser och avslutar med att skicka användaren till bokningssidan.

## 8. Hämta platser från databasen

För att hämta alla platser i en viss rad lägger vi till denna lilla going i vårt reepository:

````kotlin
fun findAllBySeatRow(row: Char): List<Seat>
````

Spring Data JPA använder något som heter Derived Query Methods. Den har bestämt vad vissa ord betyder och så kedjar jag ihop dem när jag gör mina egna metoder som inte finns ready-made i JpaRepository. Så vad betyder min metod?

findAll = hämtar alla matchande poster. “SELECT stjärna” (blir kursivt om jag använder en stjärna i löptext i markdown)
By = nu kan vi sätta ett villkor på vårt sök. “WHERE”
SeatRow = namnet på egenskapen i vår entitet vi vill söka på. Hade vi inte döpt om varibalen i vårt projekt så hade vi behövt döpa metoden till findAllByRow(). Namnen på variabeln och kolumnen behöver dock inte matcha, det kan vi lösa med @column-anoteringen.

## 9. Förklara varför en vanlig klass ofta är ett bättre val för JPA-entiteter.

Vi har återkommit till mitt kontrollbehov och att det inte alltid är så dåligt. Nu har vi återtagit kontrollen över klassen och slipper vissa trista följder av att låta klassen vara en data-klass.

Ett exempel är equals(), hashCode() och toString() som genereras automatiskt utifrån den primära konstruktorn. Detta kan såklart skapa massor av problem. Vi kan såklart overridea dessa tre metoder, men då kan vi ju lika gärna ta bort “data” och skriva våra metoder.

exempel på problem med equals o hashcode:

- två objekt som representerar samma sittplats i databasen ser equals() som olika bara för att priset har ändrats.
- hashCode() kan göra så att objektets hashkod förändras, ifall vi redan lagt in den i ett hashset, när vi persistat den i databasen. Då kan det vara så att vi inte hittar objeketet tack vare att hashkoden är en annan än den som sattes först och vi kanske inte hittar vårt objekt i hashsetet.

Även om vi har löst problemet med de tre klassiska metoderna så kvarstår den riktigt stora boven copy()!!

Varför är det så farligt då?
1. Den går inte att overridea (läskigt med tanke på vad vi kommer till härnäst)
2. DEN KOPIERAR PRIMÄRNYCKELN!!

Titta på detta:

````kotlin
val seat1 = seatRepository.findById(1L).get()
val seat2 = seat1.copy(price = BigDecimal("25.00"))
````

Du har två objekt i minnet och tänker därför att du kan skapa en ny sittplats, så du gör såhär:

````kotlin
seatRepository.save(seat2)
````

För att citera Pretty Woman: “Big mistake! HUGE mistake!”

Seat2 har ju redan ett Id från data-klassens copy() så Spring data JPA tänker “jamen här har vi ju redan en sittplats” och anropar merge()! Hibernate lyssnar och gör vad den blir tillsagd att göra: uppdatera sittplatsen med id 1, alltså seat1, persista INTE en ny sittplats! 

Absolut, lägg till id = null och du har undvikt denna katastrof. Men det är otroligt enkelt att glömma och lika enkelt som det är att glömma är det att bara göra data-klassen till en vanlig klass.

## 10. Databasgenererade ID:n

@Id är en otroligt genomskinlig annotering. Den talar om för JPA att denna variabel är tabellens primärnyckel och hur vi identifierar vår entitet. @GeneratedValue säger till vår databas hur vi genererar vårat id, att det genereras när datbasen för sin insert, Hibernate hämtar sedan det generarde värdet åt oss och tilldelar det till vårt seat-objekt. Mycket snyggt! Long? innebär att det får vara null och = null att vi inte behöver skriva något, det är alltid null när det skapas.

Eftersom ID:t genereras av vår databas så har vår sittplats inget ID när vi skapar vårt objekt. Objektet i minnet och raden i databasen har ingen “magisk” kontakt. I teorin kan objektet i minnet och den framtida raden i databasen se helt olika ut för tillfället, det är Spring data JPA och hibernate som tar vårt objekt och “skriver av” det i databasen. Det är inte själva objektet som sätts in i databasen, objeketet är en beskrivning av vad vi vill få in i databasen.