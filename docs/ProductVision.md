# FlowDesk – Produktvision

## Vision
För mindre verksamheter som har vuxit ur mejl och Excel men tycker att Jira och
ServiceNow är för tunga är FlowDesk ett ärendehanteringssystem där varje
ärendetyp får sitt eget arbetsflöde – och där varje avslutat ärende gör nästa
bedömning bättre. Till skillnad från verktyg som bara visar vad som ska göras
använder FlowDesk historiken över vad som faktiskt har gjorts som underlag för
prognoser och beslut.

## Målgrupp
Små organisationer och team som hanterar återkommande ärenden: en IT-support på
ett mindre företag, en bostadsrättsförening, en skoladministration. De behöver
ordning och spårbarhet i det dagliga arbetet – och underlag för att kunna svara
på frågor som "hur lång tid tar det här?" och "var fastnar vi?".

## Problem
1. **Ärenden försvinner.** I en delad inkorg är det oklart vad som är hanterat,
   vad som väntar och vem som äger ärendet.
2. **Alla ärenden är inte likadana.** En felanmälan, en beställning och en
   ansökan kräver olika steg, men enkla verktyg behandlar allt som en lista.
3. **Fel person gör fel sak.** Vem som helst kan stänga eller godkänna ett
   ärende, och regler finns bara i huvudet.
4. **Uppskattningar bygger på magkänsla.** Hur lång tid ett ärende tar är en
   gissning, och det finns inget underlag att visa upp.
5. **Flaskhalsar syns inte.** Ingen vet i vilket steg ärenden fastnar eller var
   arbetsbelastningen är för hög – förrän något redan har gått fel.

## Lösning

### Ärendehantering
| Problem | Funktion | Vad det ger användaren |
|---|---|---|
| Ärenden försvinner | **Ärendetavla och listvy** med status, ansvarig och filter | Full överblick över vad som pågår |
| Olika ärendetyper | **Konfigurerbara arbetsflöden** – steg och tillåtna övergångar per ärendetyp, utan kod | Varje ärendetyp följer rätt process |
| Fel person gör fel sak | **Rollbaserade övergångar** – bara giltiga steg, och bara för rätt roll | Regler som systemet upprätthåller |

### Analys och beslutsunderlag
| Problem | Funktion | Vad det ger användaren |
|---|---|---|
| Magkänsla | **Förväntad handläggningstid** – nya ärenden jämförs med avslutade ärenden av samma typ | En prognos med underlag i stället för en gissning |
| Flaskhalsar syns inte | **Tid per steg** – historiken visar hur länge ärenden ligger i varje steg | Konkreta förbättringsområden i processen |
| Beslutsunderlag saknas | **Dashboard** med ledtid per ärendetyp, flaskhalsar och arbetsbelastning per roll | Fakta att fatta beslut på |

**Grunden för båda delarna är en fullständig historik.** Varje statusbyte
loggas med vem, vad och när. Det ger spårbarhet i det dagliga arbetet och är
samtidigt den data som prognoserna bygger på – utan att något behöver
importeras.

## Så hänger det ihop
1. **Ärenden hanteras** genom sina arbetsflöden.
2. **Historiken växer** automatiskt för varje steg som tas.
3. **Prognoserna förbättras** ju mer historik som finns.
4. **Besluten blir bättre** – om bemanning, processer och deadlines.

## Vad FlowDesk *inte* är
- Inte ett projektplaneringsverktyg med sprintar och backlog.
- Inte ett CRM-system med kundregister och försäljning.
- Inte en fullskalig processmotor (BPMN) – flödena ska kunna byggas av en
  administratör utan teknisk bakgrund.

**Förutsättning:** Prognoserna blir träffsäkra först när det finns historik.
Innan dess fungerar FlowDesk fullt ut som ärendehanterare, och analysdelen
växer i värde med tiden.

## Framgångsmått
- En administratör kan skapa ett nytt arbetsflöde från grunden utan att
  skriva kod.
- Ogiltiga statusövergångar är omöjliga att genomföra, vilket verifieras med
  automatiska tester.
- Varje ärendes fullständiga historik kan visas från skapande till avslut.
- Avvikelsen mellan förväntad och faktisk handläggningstid minskar i takt med
  att historiken växer.

## Avgränsning (MoSCoW)
- **Måste:** ärendetyper med konfigurerbara steg, rollbaserade övergångar,
  fullständig historik, ärendevy.
- **Bör:** tid per steg, förväntad handläggningstid, dashboard.
- **Kan:** automatiseringsregler, deadlinerisk med eskalering, LLM-analys av
  ärendens komplexitet.
- **Inte nu:** import från externa system, grafisk flödeseditor, kostnadsförslag.

## Känsla och ton
Strukturerad men inte stel. Gränssnittet ska se professionellt ut från start
och kännas bekant för den som använt ett kalkylark eller en ärendetavla. Det
ska vara lätt att göra rätt och svårt att göra fel – och systemet ska bli
smartare ju längre det används.