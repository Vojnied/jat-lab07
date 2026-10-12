# JAT - 5. cvičení

Požijte stávající projekt z minulého cvičení nebo z
<https://gitlab.vsb.cz/jez04-vyuka/jat>, pripadne vytvořte 
nový Maven projekt z archetypu `io.github.jez04-cs:jakarta-jsf-quickstart`

## Interceptor s autentizací a autorizací

Cílem cvičení je postupně sestavit jednoduchý autentizačně-autorizační mechanismus pomocí CDI
interceptoru. Postupujte po krocích níže, každý si samostatně odzkoušejte (vypsáním do konzole,
prohlížečem...), než půjdete dál.

### 1. Základní interceptor

- Vytvořte vlastní interceptor binding anotaci, např. `@Secure`
  (`@InterceptorBinding`, `@Target({TYPE, METHOD})`, `@Retention(RUNTIME)`).
- Vytvořte třídu `SecureInterceptor` oznacenou `@Interceptor` a stejnou anotací `@Secure`,
  s metodou oznacenou `@AroundInvoke`, která zatím jen vypíše do konzole název volané metody
  (`context.getMethod().getName()`) a zavolá `context.proceed()`.
- Anotací `@Secure` oznacte libovolnou metodu (např. `TricycleController.getAll()`) a vyzkoušejte,
  že se při jejím zavolání v konzoli objeví výpis.

### 2. LoginController

- Vytvořte `@Named @SessionScoped` bean `LoginController`, který bude simulovat přihlášeného
  uživatele.
- Bean bude mít pole `loggedUser` (jméno) a metody `login()` / `logout()`, které jméno nastaví,
  resp. zruší. Metoda `login()` ať si jméno vybere náhodně z připraveného pole jmen.
- Do `index.xhtml` přidejte tlačítka Login/Logout a výpis přihlášeného uživatele.
- Do `SecureInterceptor` si `LoginController` injectujte a pokud `loggedUser == null`, vyhoďte
  výjimku (např. `SecurityException`).

Jména a rolke pro náhodný výběr:
````java
    private static final String[] names = new String[]{"David", "Petr", "Jana", "Lukas", "Eva", "Martin", "Tereza", "Jakub"};
    private static final String[] roles = new String[]{"student", "teacher", "admin", "dean"};
````

### 3. Role

- Do `LoginController` přidejte pole `role` a pole možných rolí (`student`, `teacher`, ...), ze
  kterého se při loginu také náhodně vybírá.
- Vytvořte novou anotaci `@Roles` s atributem `String[] value()`, kterou lze umístit na metodu
  (případně i na celou třídu jako výchozí hodnotu) a vyjmenovat v ní role, které k metodě mají
  přístup.
- V `SecureInterceptor` anotaci `@Roles` přečtěte (`context.getMethod().getAnnotation(Roles.class)`,
  případně padněte zpět na anotaci na třídě) a pokud je definovaná, ověřte, že
  `loginController.getRole()` je v povoleném výčtu - jinak vyhoďte výjimku.

````java
        Roles roles = context.getMethod().getAnnotation(Roles.class);
        if (roles == null) {
            roles = context.getTarget().getClass().getAnnotation(Roles.class);
        }
````

### 4. Chybová stránka

- Zařiďte, aby se vyhozená výjimka uživateli zobrazila smysluplně, např. pomocí `<error-page>`
  v `web.xml` a vlastní stránky `error.xhtml` zobrazující hlášku z výjimky.
- Vyzkoušejte to na stránce, která data vypisuje přes `h:dataTable`
  (`value="#{tricycleController.all}"`), a všimněte si, že se chování liší podle toho, jestli
  výjimka vznikne při kliknutí na tlačítko (`commandButton`), nebo až při renderování tabulky.

### 5. Rozlišení fáze JSF lifecycle

- Zjistěte, proč výjimka vyhozená během renderování (např. EL getter volaný z `h:dataTable`) může
  nastat v situaci, kdy je HTTP odpověď už částečně odeslaná ("committed"), a přesměrování na
  chybovou stránku tak není možné.
- V interceptoru rozlište aktuální fázi JSF lifecycle pomocí
  `FacesContext.getCurrentInstance().getCurrentPhaseId()`:
  - Pokud jde o `PhaseId.INVOKE_APPLICATION` (tzn. šlo o akci tlačítka/odkazu), výjimku vyhoďte
    jako dříve.
  - V ostatních fázích (typicky renderování) chráněnou metodu nevolejte a vraťte místo toho
    rozumnou defaultní hodnotu podle návratového typu (prázdná kolekce, `null`, `false`, `0`...).
- Chybu i tak zalogujte a přidejte jako `FacesMessage` do `FacesContext`
  (`FacesContext.getCurrentInstance().addMessage(...)`), aby se dala zobrazit přímo na stránce,
  např. pomocí `<h:messages globalOnly="true"/>`.
- Pozor na umístění `<h:messages/>` v rámci stránky - musí se v komponentovém stromu nacházet AŽ
  ZA komponentou, která chráněnou metodu volá (např. za `h:dataTable`), jinak se zpráva vyrenderuje
  dřív, než ji interceptor přidá do fronty, a nikdy se nezobrazí.

````java
    private static Object getDefaultValue(Class<?> returnType) {
        if (returnType == void.class || returnType == Void.class) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == float.class) {
            return 0f;
        }
        if (returnType == double.class) {
            return 0d;
        }
        if (returnType == char.class) {
            return '\u0000';
        }
        if (List.class.isAssignableFrom(returnType)) {
            return Collections.emptyList();
        }
        if (Set.class.isAssignableFrom(returnType)) {
            return Collections.emptySet();
        }
        if (Map.class.isAssignableFrom(returnType)) {
            return Collections.emptyMap();
        }
        return null;
    }
````

### 6. Facelet šablona

- Stránky `index.xhtml`, `tricycle.xhtml` a `children.xhtml` mají stejné `h:head` (Bootstrap,
  FontAwesome) i stejný menu bar - to je typický případ pro Facelet šablonu (`ui:composition`
  `template`, `ui:insert`/`ui:define`, `ui:param`).
- Vytvořte `WEB-INF/templates/layout.xhtml`, které obsahuje společnou kostru stránky: `h:head`
  s `<ui:insert name="title">`, menu bar (vč. Login/Logout a výpisu uživatele a role - dosud byl
  jen na `index.xhtml`, v šabloně bude automaticky na všech stránkách) a `<ui:insert name="content"/>`
  pro obsah konkrétní stránky.
- Aktivní položku menu zvýrazněte podle parametru, který si stránka do šablony předá, např.
  `styleClass="nav-link #{activePage == 'tricycle' ? 'active' : ''}"`.
- Každou z stránek `index.xhtml`, `tricycle.xhtml`, `children.xhtml` převeďte na pouhý
  `<ui:composition template="/WEB-INF/templates/layout.xhtml">` s `<ui:param name="activePage" .../>`
  a `<ui:define name="title">`/`<ui:define name="content">` obsahujícím jen to, co je pro danou
  stránku specifické.
- `<ui:include>` na komponentu s `h:messages` (viz krok 5) přesuňte do šablony, a to AŽ ZA
  `<ui:insert name="content"/>` - musí se v komponentovém stromu renderovat po obsahu stránky,
  jinak znovu narazíte na problém z kroku 5 (zpráva ještě nebude ve frontě).

````xml
<!-- WEB-INF/templates/layout.xhtml (výřez) -->
<ui:insert name="content"/>
<ui:include src="/WEB-INF/includes/securityMessages.xhtml"/>
````

````xml
<!-- tricycle.xhtml -->
<ui:composition template="/WEB-INF/templates/layout.xhtml"
                 xmlns="http://www.w3.org/1999/xhtml"
                 xmlns:f="jakarta.faces.core"
                 xmlns:h="jakarta.faces.html"
                 xmlns:ui="jakarta.faces.facelets">
    <ui:param name="activePage" value="tricycle"/>
    <ui:define name="title">Tricycle table</ui:define>
    <ui:define name="content">
        <!-- h:dataTable a zbytek obsahu stránky -->
    </ui:define>
</ui:composition>
````

## Způsob odevzdání
Projekt odevzdejte do systému Kelvin (právě jste zde). Nahrajde zde celý adesář **src** a soubor **pom.xml**
dle níže zobrazeného odkazu na video.

Následně bude projekt zkompilován a provedou se Unit Testy. Vzhledem k povaze projektu a prozatímnímu
testovacímu využití systému Kelvin v předmětu Java 1 v případě selhání nezoufejte.

Jedná se o pomocný test, vše bude ještě hodnoceno ručně. Důležité je nahrát soubory aby bylo možno vše vyhodnotit
a provést analýzu na plagiáty. Věřím, že je to je formalita a všichni z Vás tvoří vlastní kód.

[Podrobný popis odevzdání do Kelvinu](https://swi.cs.vsb.cz/jezek/student-information/Java1/kelvin-submision.html)
