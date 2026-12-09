# CHEAT or repeat!

**Game Design Document (GDD)**

**Autoři:** Nghiem Trinh Kien, Pelúch Roman, Demirci Ekber

---

# 1. Námět a cíl hry

Denis je líný a prokrastinující student, který se měl během vánočních prázdnin učit na zkouškové období, které mu začíná 4. ledna. Místo toho jedl cukroví, spal, sledoval vánoční filmy a každý den se válel na gauči. Denis totiž nemá rád učení.

Prázdniny skončily a Denis má za dva dny psát tři závěrečné testy, ale nic neumí. Proto se rozhodne, že místo učení půjde další den do školy a pokusí se sehnat všechny potřebné taháky, informace a zadání testu.

### Základní informace

- **Hlavní postava:** Denis, student snažící se projít do dalšího ročníku pomocí podvádění.
- **Prostředí:** Školní budova obsahující vstupní halu, toaletu, třídu, knihovnu, dvůr, kabinet a zkoušející třídu.
- **Cíl hry:** Získat všechny potřebné taháky, zjistit důležité informace, získat klíč od kabinetu a vyfotit zadání testu.
- **Začátek:** Denis vstoupí do školy a nachází se ve vstupní hale. U sebe má pouze telefon.

### Konec hry

**Good ending – výhra**

Denis získal všechny potřebné taháky, informace a vyfotil zadání testu. Druhý den přijde do školy připravený a úspěšně složí všechny tři zkoušky.

**Bad ending – prohra**

Denis nezískal všechny potřebné materiály nebo nesplnil některé důležité podmínky. Druhý den nezvládne zkoušky a musí opakovat semestr.

---

# 2. Mapa hry

Škola se skládá z několika propojených místností. Hráč začíná ve vstupní hale, odkud se může dostat do dalších částí školy.

### Propojení místností

| Místnosti | Podmínka vstupu |
|---|---|
| Vstupní hala ↔ Toaleta | Volný průchod |
| Vstupní hala ↔ Třída | Volný průchod |
| Vstupní hala ↔ Knihovna | Volný průchod |
| Knihovna ↔ Dvůr | Volný průchod |
| Knihovna ↔ Kabinet | Vyžaduje klíč |
| Dvůr ↔ Zkoušející třída | První den pouze přes okno a po rozptýlení dozorce |

### Speciální pravidla pohybu

**První den:**
- Denis se do zkoušející třídy dostane z nádvoří přes okno.
- Musí nejprve rozptýlit dozorce pomocí fantasy knihy.
- Po prozkoumání učebny a změně zasedacího pořádku se musí vrátit stejným oknem na dvůr.

**Druhý den:**
- Zkoušející třída je přístupná normálně přes školní chodbu a třídu.
- Vstup přes okno již není potřeba.

**Kabinet:**
- Kabinet se nachází v knihovně.
- Přístup je možný pouze pomocí učitelského klíče.
- Po vyfotografování testu musí Denis kabinet zamknout a vrátit klíč na jeho původní místo.

---

# 3. Lokality

## 3.1 Vstupní hala

- **Popis:** Velká hala s lavičkami, vedle kterých se nacházejí odpadkové koše. Uprostřed haly stojí paní vrátná a na lavičkách sedí studenti.
- **Předměty:** Tahák na matematiku (v koši), školní plánek.
- **NPC:** Studenti, paní vrátná.

### Možné akce
- Promluvit si s paní vrátnou – získání školního plánku.
- Promluvit si se studenty – nepovinná konverzace.
- Prohledat koš – získání matematického taháku.

### Důležitost
Hráč zde začíná. Může získat první tahák a školní plánek.

## 3.2 Toaleta

- **Popis:** Pánská toaleta, na které se nacházejí studenti, protože vynechávají hodinu. Denis nemá možnost vstoupit na dámskou toaletu.
- **Předměty:** Kontakty na studenty z vyššího ročníku.
- **NPC:** Studenti.

### Možné akce
- Promluvit si se studenty – Denis získá kontakty na starší studenty.
- Použít telefon a zavolat starším studentům – získání programátorského taháku.

### Důležitost
Kontakty jsou nezbytné pro získání programátorského taháku. Bez kontaktů není možné telefonem zavolat.

## 3.3 Třída

- **Popis:** Prázdná třída s učitelským stolem před tabulí.
- **Předměty:** Klíč ke kabinetu (v zásuvce učitelského stolu), pero (na stole).
- **NPC:** Žádné.

### Možné akce
- Prohledat učitelský stůl – nalezení klíče ke kabinetu.
- Sebrat klíč.
- Sebrat pero.
- Vrátit klíč do původní zásuvky pomocí příkazu `poloz klic`.

### Důležitost
Denis zde získá klíč, který potřebuje k otevření kabinetu. Pero potřebuje ke změně zasedacího pořádku ve zkoušející třídě.

Klíč musí být po použití vrácen do původní zásuvky učitelského stolu.

## 3.4 Knihovna

- **Popis:** Knihovna s regály plnými knih. Slouží také jako studovna pro studenty.
- **Předměty:** Fantasy kniha, romantická kniha, kriminální kniha, počítač s databázovým tahákem.
- **NPC:** Studenti, knihovník.

### Možné akce

**Studenti:**
- Promluvit si se studenty – Denis ze stresu ztratí auru.
- Tato interakce je pouze humorná a nemá vliv na průběh hry.

**Knihovník:**
- Promluvit si s knihovníkem – upozorní Denise, že se v knihovně nesmí mluvit.

**Regály:**
- Prozkoumat regály.
- Denis zjistí, že se zde nachází fantasy, romantická a kriminální kniha.
- Fantasy knihu musí získat, protože ji potřebuje k rozptýlení dozorce.
- Romantická a kriminální kniha jsou nepovinné.

**Počítač:**
- Použít počítač pomocí příkazu `pouzij pocitac`.
- Otevře se nabídka možností: prohlížeč nebo soubory.
- V prohlížeči se nachází databázový tahák.
- Denis musí otevřít prohlížeč a zobrazit tahák.
- Následně ho vyfotí telefonem pomocí příkazu `pouzij telefon na fotit`.
- V sekci soubory se nenachází nic užitečného.

### Důležitost
Knihovna obsahuje databázový tahák a fantasy knihu potřebnou k rozptýlení dozorce.

## 3.5 Dvůr

- **Popis:** Školní zahrada s lavičkami. Nachází se zde dozorce, který dohlíží na studenty.
- **Předměty:** Žádné.
- **NPC:** Dozorce, studenti v rohu nádvoří.

### Možné akce

**Studenti:**
- Promluvit si se studenty.
- Mohou poskytnout nápovědy týkající se podvádění.
- Mohou prozradit, že dozorce má rád fantasy knihy.
- Mohou poradit, že správné místo v učebně je vpředu, protože učitelé stojí vzadu.

**Dozorce:**
- Promluvit si s dozorcem – bezvýznamná konverzace.
- Použít fantasy knihu na dozorce – Denis mu knihu předá a rozptýlí ho.

Přesný příkaz:

`pouzij fantasy kniha na dozorce`

Po předání knihy:
- Fantasy kniha zmizí z inventáře.
- Dozorce se začne věnovat knize.
- Dozorce přestane hlídat.
- Jeho rozptýlení je trvalé a není časově omezené.

### Důležitost
Rozptýlení dozorce je nutnou podmínkou pro vstup do zkoušející třídy první den.

Rozhovory se studenty jsou dobrovolné. Neposkytují žádné povinné předměty ani bonusy.

## 3.6 Kabinet

**Vstup pouze s klíčem.**

- **Popis:** Prázdný učitelský kabinet. Učitelé jsou momentálně na obědě.
- **Předměty:** Zadání testu.
- **NPC:** Žádné.

### Možné akce
- Vstoupit pomocí klíče.
- Prohledat stůl a najít zadání testu.
- Použít telefon a vyfotit test.
- Opustit kabinet.
- Znovu zamknout kabinet pomocí klíče.

### Důležitost
Denis zde získá fotografii testu.

**Důležitá pravidla:**
- Test obsahuje otázky ze všech tří zkouškových předmětů.
- Denis musí test vyfotit před opuštěním kabinetu.
- Pokud kabinet opustí bez vyfocení testu, okamžitě prohrává.
- Po vyfotografování musí kabinet zamknout.
- Poté musí vrátit klíč do původní zásuvky učitelského stolu ve třídě.

## 3.7 Zkoušející třída

**První den vstup přes okno z nádvoří. Druhý den normální vstup přes školní chodbu.**

- **Popis:** Prázdná učebna, ve které se následující den konají zkoušky.
- **Předměty:** Zasedací pořádek.
- **NPC:** Žádné.

### Možné akce
- Prohledat učebnu.
- Najít zasedací pořádek.
- Pomocí pera změnit místo k sezení.
- Vybrat přední, prostřední nebo zadní část učebny.
- Vrátit papír se zasedacím pořádkem do původní zásuvky.

### Důležitost
Denis musí změnit své místo tak, aby mohl během zkoušek opisovat.

**Správné místo je vpředu.**

Důvod: Učitelé stojí vzadu, takže přední místo je pro Denise nejvýhodnější.

- Přední místo = správná volba.
- Prostřední místo = špatná volba.
- Zadní místo = špatná volba.

Pokud Denis zvolí prostřední nebo zadní místo, vede to k prohře.

Rozhovor se studenty na nádvoří může Denisovi napovědět správnou odpověď, ale není povinný.

Po změně musí Denis vrátit papír do původní zásuvky. Samotná změna zasedacího pořádku však zůstává platná.

---

# 4. Předměty

Všechny předměty označené jako „Ano“ v tabulce jsou nutné pro úspěšné dokončení hry. Každý předmět má vlastní účel a podmínky použití.

| Předmět | Místo nalezení | Získání | Funkce | Nutnost |
|---|---|---|---|---|
| Telefon | Automaticky na začátku | Automaticky | Fotografování a volání | Ano |
| Tahák (matematika) | Vstupní hala | Prohledat koš | Materiál ke zkoušce | Ano |
| Školní plánek | Vstupní hala | Promluvit s vrátnou | Mapa místností | Ne |
| Kontakty na studenty | Toaleta | Promluvit se studenty | Umožní zavolat starším studentům | Ano |
| Tahák (programování) | Telefon | Zavolat studentům | Materiál ke zkoušce | Ano |
| Klíč ke kabinetu | Třída | Prohledat učitelský stůl | Odemknutí a zamknutí kabinetu | Ano |
| Pero | Třída | Sebrat ze stolu | Změna zasedacího pořádku | Ano |
| Fantasy kniha | Knihovna | Sebrat z regálu | Rozptýlení dozorce | Ano |
| Romantická kniha | Knihovna | Sebrat z regálu | Bez zvláštní funkce | Ne |
| Kriminální kniha | Knihovna | Sebrat z regálu | Bez zvláštní funkce | Ne |
| Tahák (databáze) | Knihovna | Vyfotit v počítači | Materiál ke zkoušce | Ano |
| Test | Kabinet | Vyfotit telefonem | Zadání všech tří zkoušek | Ano |
| Zasedací pořádek | Zkoušející třída | Prohledat učebnu | Změna místa k sezení | Ano |

### Speciální pravidla předmětů

- Telefon je v inventáři od začátku hry a nelze ho ztratit.
- Kontakty na studenty se přidají do telefonu po rozhovoru se studenty na toaletě.
- Programátorský tahák se získá až po zavolání pomocí telefonu.
- Databázový tahák se získá fotografováním obrazovky počítače.
- Test se získá fotografováním v kabinetu.
- Fantasy kniha se po předání dozorci spotřebuje a zmizí z inventáře.
- Klíč musí být vrácen do původní zásuvky.
- Papír se zasedacím pořádkem se vrátí do původní zásuvky, ale změněné místo zůstává platné.

---

# 5. NPC

## 5.1 Vstupní hala – paní vrátná

- **Interakce:** `mluv vratna`
- **Role:** Poskytne Denisovi školní plánek.
- **Získáme:** Školní plánek.

Pokud už Denis plánek má, vrátná mu řekne, že další nepotřebuje.

## 5.2 Vstupní hala – studenti

- **Interakce:** `mluv studenti hala`
- **Role:** Poskytují nepovinnou konverzaci.
- **Získáme:** Žádný předmět.

V ukázce hry studenti upozorňují Denise na studenta, který byl přistižen s tahákem a musel ho vyhodit do koše.

## 5.3 Toaleta – studenti

- **Interakce:** `mluv studenti toaleta`
- **Role:** Poskytnou Denisovi kontakty na studenty z vyššího ročníku.
- **Získáme:** Kontakty, které se automaticky přidají do telefonu.

Kontakty umožní zavolat a získat programátorský tahák.

## 5.4 Knihovna – studenti

- **Interakce:** `mluv studenti knihovna`
- **Role:** Nepovinná humorná interakce.
- **Získáme:** Nic.

Denis ze stresu ztratí auru.

## 5.5 Knihovna – knihovník

- **Interakce:** `mluv knihovnik`
- **Role:** Upozorní Denise, že se v knihovně nesmí mluvit.
- **Získáme:** Nic.

## 5.6 Dvůr – dozorce

- **Interakce:** `mluv dozorce`
- **Role:** Hlídá studenty, aby nedělali nic nepovoleného.
- **Získáme:** Nic.

Dozorce musí být rozptýlen fantasy knihou, aby Denis mohl první den vstoupit do zkoušející třídy.

## 5.7 Dvůr – studenti

- **Interakce:** `mluv studenti dvur`
- **Role:** Poskytují dobrovolné nápovědy.
- **Získáme:** Žádný předmět.

Mohou poradit:
- Že dozorce má rád fantasy knihy.
- Že správné místo v učebně je vpředu.
- Několik tipů týkajících se podvádění.

Rozhovory nejsou povinné a nemají žádný bonusový efekt.

---

# 6. Herní mechaniky

## 6.1 Pohyb mezi lokalitami

**Spuštění:** Hráč zadá příkaz `jdi <mistnost>`.

Příklady:
- `jdi hala`
- `jdi knihovna`
- `jdi dvur`
- `jdi toaleta`
- `jdi trida`
- `jdi kabinet`
- `jdi zkousejici trida`

**Průběh:**
1. Hra zkontroluje, zda z aktuální místnosti vede cesta do požadované místnosti.
2. Zkontroluje případné podmínky vstupu.
3. Pokud je cesta volná, změní aktuální lokaci hráče.
4. Vypíše popis nové místnosti, dostupné předměty a přítomné NPC.

**Neúspěch:**
- Pokud cesta neexistuje, hra vypíše: „Tudy se sem nedostaneš.“
- Pokud jsou dveře zamčené, hra oznámí, že jsou zamčené.
- Pokud dozorce stále hlídá, hra oznámí, že vstup není možný.
- Pokud hráč zvolí nesprávný způsob vstupu do zkoušející třídy, hra ho nepustí.

## 6.2 Inventář a sbírání/používání předmětů

**Spuštění:**
- `seber <predmet>`
- `poloz <predmet>`
- `pouzij <predmet>`
- `pouzij <predmet> na <moznost>`
- `inventar`

**Průběh:**
- Příkaz `seber` přesune předmět z aktuální lokality do inventáře.
- Příkaz `poloz` odstraní předmět z inventáře a umístí ho na určené místo.
- Příkaz `pouzij` využije funkci předmětu, pokud ho lze v dané situaci použít.
- Příkaz `inventar` vypíše aktuální předměty a obsah telefonu.

**Neúspěch:**
- Pokud předmět v místnosti není, hra vypíše: „Předmět není k nalezení.“
- Pokud hráč předmět nemá, hra ho o tom informuje.
- Pokud použije předmět v nesprávné situaci, hra oznámí, že akce nic nezměnila.

## 6.3 Dialogy a interakce s NPC

**Spuštění:** `mluv <npc>`

**Průběh:**
- NPC vypíše dialog odpovídající aktuálnímu stavu hry.
- Některé dialogy mohou změnit herní stav nebo poskytnout předmět.
- Některé dialogy jsou pouze informační nebo humorné.

## 6.4 Telefon

Telefon má dvě hlavní funkce: volání a fotografování.

**Spuštění:** `pouzij telefon`

Otevře se nabídka možností:
- Zavolat.
- Fotit.

**Volání:**
- Je dostupné až po získání kontaktů na toaletě.
- Příkaz: `pouzij telefon na zavolat`
- Denis zavolá starším studentům a získá programátorský tahák.

**Fotografování:**
- Příkaz: `pouzij telefon na fotit`
- V knihovně lze vyfotit databázový tahák z počítače.
- V kabinetu lze vyfotit zadání testu.

## 6.5 Počítač v knihovně

**Spuštění:** `pouzij pocitac`

Otevře se nabídka:
- Prohlížeč.
- Soubory.

**Prohlížeč:**
- Obsahuje databázový tahák.
- Denis ho musí otevřít a zobrazit.
- Poté ho vyfotí telefonem.

**Soubory:**
- Neobsahují nic užitečného.

## 6.6 Rozptýlení dozorce

**Spuštění:** `pouzij fantasy kniha na dozorce`

**Průběh:**
1. Hra ověří, zda má Denis fantasy knihu.
2. Denis ji předá dozorci.
3. Kniha zmizí z inventáře.
4. Dozorce se začne věnovat knize.
5. Stav dozorce se nastaví na `zaneprázdněný = true`.

Tento stav je trvalý a zůstává aktivní až do konce hry.

## 6.7 Změna zasedacího pořádku

**Podmínky:**
- Denis se nachází ve zkoušející třídě.
- Má u sebe pero.

**Průběh:**
1. Prohlédne zasedací pořádek.
2. Pomocí pera zvolí nové místo.
3. Vybere přední, prostřední nebo zadní část.
4. Správnou volbou je přední část.
5. Po změně vrátí papír do původní zásuvky.

Změna místa zůstává platná i po vrácení papíru.

## 6.8 Otevření a zamčení kabinetu

**Otevření:**
- Denis musí mít klíč.
- Nachází se v knihovně.
- Použije příkaz `pouzij klic`.
- Kabinet se odemkne a Denis může vstoupit.

**Fotografování testu:**
- Denis musí najít zadání testu.
- Použije telefon pomocí příkazu `pouzij telefon na fotit`.
- Test obsahuje otázky ze všech tří předmětů.

**Zamčení:**
- Denis opustí kabinet.
- Použije příkaz `pouzij klic`.
- Kabinet se znovu zamkne.
- Poté se vrátí do třídy.
- Použije `poloz klic` a vrátí klíč do původní zásuvky učitelského stolu.

Pokud Denis opustí kabinet bez vyfocení testu, okamžitě prohrává.

## 6.9 Ukončení prvního dne

**Spuštění:** `jdi domu`

Denis může tento příkaz zadat kdykoliv během hry.

Aby mohl odejít, musí splnit pouze dvě podmínky:
1. Kabinet je zamčený.
2. Klíč je vrácený na původní místo v zásuvce učitelského stolu.

Není potřeba:
- Vrátit fantasy knihu.
- Znovu zaměstnat nebo rozptýlit dozorce.
- Obnovit původní zasedací pořádek.
- Vrátit ostatní předměty.

Pokud Denis odejde bez všech potřebných taháků nebo s nesprávně změněným zasedacím pořádkem, může přesto odejít, ale následující den dostane bad ending.

Po splnění podmínek se hra přesune do druhého dne.

## 6.10 Druhý den – zkoušky

Následující den Denis přichází do školy a přes běžnou školní chodbu vstupuje do zkoušející třídy.

Hra vyhodnotí, zda splnil všechny podmínky pro úspěšné složení tří zkoušek.

**Good ending:**
- Denis získal všechny povinné taháky.
- Vyfotil zadání testu.
- Změnil zasedací pořádek na přední místo.
- Splnil potřebné podmínky pro úspěšné složení zkoušek.

**Bad ending:**
- Denis nesplnil jednu nebo více potřebných podmínek.
- Nezískal všechny potřebné materiály nebo zvolil nesprávné místo.
- Zkoušky nezvládne a musí opakovat semestr.

---

# 7. Herní data a jejich načtení

Aby bylo možné herní svět snadno rozšiřovat bez zásahu do hlavní logiky programu, hra může při spuštění načíst výchozí data ze souborů, například textových nebo konfiguračních souborů ve složce `resources`.

### Lokality
Každá lokalita obsahuje:
- Jedinečný identifikátor.
- Název místnosti.
- Popis.
- Seznam sousedních místností.
- Případné podmínky vstupu.

### Předměty
Každý předmět obsahuje:
- Identifikátor.
- Název.
- Popis.
- Výchozí lokalitu.
- Informaci, zda ho lze sebrat.
- Informaci, zda se po použití spotřebuje.
- Funkci a podmínky použití.

### NPC
Každá postava obsahuje:
- Identifikátor.
- Roli.
- Výchozí lokalitu.
- Dialogy.
- Případné proměnné určující její aktuální stav.

---

# 8. Uložení a načtení hry

Hra umožňuje uložit aktuální postup příkazem `uloz` a obnovit ho příkazem `nacti`.

Do ukládacího souboru se nezapisují statické popisy místností, ale pouze dynamický stav, který se během hraní mění.

### Ukládané informace

- **Stav hráče:** Identifikátor aktuální lokality.
- **Inventář:** Seznam identifikátorů předmětů, které má hráč u sebe.
- **Telefon:** Získané kontakty a dostupné funkce.
- **Stav předmětů ve světě:** Které předměty byly sebrány nebo spotřebovány.
- **Stav prostředí:** Například zda je kabinet zamčený nebo odemčený.
- **Stav NPC:** Zda je dozorce zaneprázdněný.
- **Zasedací pořádek:** Zda byl změněn a jaké místo Denis zvolil.
- **Stav testu:** Zda byl vyfotografován.
- **Stav prvního dne:** Zda Denis splnil podmínky pro odchod a přechod do druhého dne.

Důležité je, aby se po načtení hry obnovil skutečný stav prostředí a předmětů a aby se například fantasy kniha neobjevila znovu, pokud už byla předána dozorci.

---

# 9. Ovládání a komunikace s hráčem

Hráč ovládá Denise pomocí jednoduchých textových příkazů bez diakritiky.

### Použitelné příkazy

| Příkaz | Funkce |
|---|---|
| `jdi <mistnost>` | Přesune hráče do jiné místnosti |
| `prohledni` | Zobrazí informace o aktuální místnosti |
| `prohledni <predmet>` | Prohlédne předmět a popíše jeho funkci |
| `seber <predmet>` | Přesune předmět do inventáře |
| `poloz <predmet>` | Položí předmět z inventáře |
| `pouzij <predmet>` | Použije předmět |
| `pouzij <predmet> na <moznost>` | Použije předmět na konkrétní objekt nebo postavu |
| `mluv <npc>` | Zahájí rozhovor s NPC |
| `inventar` | Zobrazí aktuální inventář a obsah telefonu |
| `uloz` | Uloží aktuální postup |
| `nacti` | Načte poslední uložený postup |
| `napoveda` | Zobrazí dostupné příkazy |
| `jdi domu` | Pokusí se ukončit první den |

### Příklady příkazů

```text
jdi knihovna
prohledni regaly
seber fantasy kniha
pouzij fantasy kniha na dozorce
pouzij telefon
pouzij telefon na zavolat
pouzij pocitac
pouzij telefon na fotit
pouzij klic
poloz klic
mluv studenti dvur
inventar
jdi domu
```

### Chybné příkazy

**Neznámý příkaz:**

Hra vypíše:

„Denis ti nerozumí. Popros o nápovědu pro seznam příkazů.“

**Chybějící parametr:**

Například pokud hráč zadá pouze `jdi`, hra se zeptá:

„Kam? Upřesni prosím.“

**Neproveditelná akce:**

Pokud hráč zkusí vstoupit do místnosti, do které nemá přístup, hra vypíše konkrétní důvod, proč akci nelze provést.

Například:
- „Tudy se sem nedostaneš.“
- „Dveře jsou zamčené.“
- „Dozorce stále hlídá.“

---

# 10. Ukázka hry

**Poznámka:** Následující ukázka není kompletním průchodem celou hrou. Slouží pouze jako příklad některých příkazů, dialogů a interakcí. Neobsahuje všechny herní mechaniky ani všechny možné akce.

## Začátek

Denis jde do školy s jediným cílem, a to sehnat všechny taháky, aby uspěl u zkoušek.

Vstoupí do VSTUPNÍ HALY. Uprostřed haly stojí paní vrátná a na boku místnosti sedí studenti na lavičkách. Vedle laviček jsou plné koše.

## Průběh

**Příkaz:**

`mluv vratna`

Vrátná: „Jsi ztracený? Tady máš školní mapu.“

Denis obdržel školní plánek. Pro zobrazení inventáře napiš `inventar`.

**Příkaz:**

`inventar`

Inventář: Školní plánek, telefon.

**Příkaz:**

`pouzij skolni mapa`

Momentálně jsi ve vstupní hale. Ta vede na toaletu, do třídy a do knihovny.

**Příkaz:**

`mluv vratna`

Vrátná: „Jedna mapa ti stačí! Šetříme papírem.“

**Příkaz:**

`mluv studenti hala`

Studenti v hale: „Denisi, ty ses neučil viď? Ať tě nenapadne podvádět, už jednoho studenta našli s tahákem. Musel ho vyhodit do koše, odešel docela frustrovaný.“

**Příkaz:**

`prohledni kos`

Denis prohlédl koš a našel zmiňovaný tahák na matematiku.

**Příkaz:**

`jdi toaleta`

Denis šel na pánskou toaletu. Na dámskou nemá právo. V poslední kabince sedí studenti, kteří nešli na hodinu.

**Příkaz:**

`mluv studenti toaleta`

Studenti na toaletě: „Taky ses neučil? Naštěstí mám kontakty ze staršího ročníku, kteří mi pomohli. Tady máš.“

Denis obdržel kontakty na studenty z vyššího ročníku. Automaticky se přidaly do telefonu.

**Příkaz:**

`pouzij telefon`

Otevřel jsi telefon. Chceš zavolat studentům, nebo fotit?

**Příkaz:**

`pouzij telefon na zavolat`

Denis zavolal studentům a obdržel programátorský tahák.

**Příkaz:**

`jdi hala`

Denis se vrátil do vstupní haly.

**Příkaz:**

`jdi knihovna`

Denis šel do knihovny. Nalevo byly regály knih, uprostřed byl knihovník a napravo byl malý prostor pro studenty na učení.

**Příkaz:**

`pouzij skolni mapa`

Aktuálně jsi v knihovně. Knihovna vede na dvůr a do učitelského kabinetu.

**Příkaz:**

`jdi kabinet`

Kabinet je přístupný pouze s učitelským klíčem.

**Příkaz:**

`prohledni regaly`

V regálech tě zaujaly tyto knihy: fantasy kniha, romantická kniha a kriminální kniha.

**Příkaz:**

`seber fantasy kniha`

Vzal sis fantasy knihu. Pro zobrazení napiš `inventar`.

---

## Konec hry – Good ending

**Příkaz:**

`jdi domu`

Denis se rozhodl, že dnešní shánění taháků mu stačilo. Další den šel do školy.

Vstoupil do vstupní haly. Uprostřed haly stojí paní vrátná a na boku místnosti sedí studenti na lavičkách. Vedle laviček jsou už prázdné koše.

**Příkaz:**

`mluv studenti hala`

Studenti v hale: „Hodně štěstí!“

**Příkaz:**

`jdi trida`

Denis šel do třídy. Teď už je třída plná studentů čekajících na zahájení hodiny.

**Příkaz:**

`jdi zkousejici trida`

Denis vešel do zkoušející třídy sebevědomě. Po krutých šesti hodinách psaní testů získal ze všeho maximální počet bodů a úspěšně dokončil semestr!

„Neučil ses? Tak buď jak Denis!“

## Konec hry – Bad ending

**Příkaz:**

`jdi domu`

Denis se rozhodl, že dnešní shánění taháků mu stačilo. Další den šel do školy.

Vstoupil do vstupní haly. Uprostřed haly stojí paní vrátná a na boku místnosti sedí studenti na lavičkách. Vedle laviček jsou už prázdné koše.

**Příkaz:**

`mluv studenti hala`

Studenti v hale: „Hodně štěstí!“

**Příkaz:**

`jdi trida`

Denis šel do třídy. Teď už je třída plná studentů čekajících na zahájení hodiny.

**Příkaz:**

`jdi zkousejici trida`

Denis vešel do zkoušející třídy sebevědomě. Čekalo ho šest hodin psaní testů. Po pár hodinách zjistil, že není dostatečně připraven a testy nedodělal.

Bohužel bude muset semestr opakovat.

„Neber si příklad z Denise a začni se učit!“