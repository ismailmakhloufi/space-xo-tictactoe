package com.example.myapplication;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.core.content.ContextCompat;
import com.google.android.material.snackbar.Snackbar;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class GeoBingoActivity extends AppCompatActivity {

    private static final int GRID_SIZE = 3;
    private String currentPlayer = "X";

    private final String[][] board      = new String[GRID_SIZE][GRID_SIZE];
    private final String[][] ownerBoard = new String[GRID_SIZE][GRID_SIZE];

    private int scoreX = 0, scoreO = 0;
    private int lastMapIndex = -1;
    private boolean matchRecorded = false;

    private String playerXName = "Joueur X";
    private String playerOName = "Joueur O";

    private TextView tvMapName, tvTourGeo, tvGeoScoreX, tvGeoScoreO, tvGeoPoints;
    private EditText etReponse;
    private Button btnValider, btnNewMap;
    private GridLayout geoGrid;
    private GeoMap currentMap;

    // ─── Helper to build GeoMap correctAnswers map ───────────────────────────
    private static Map<String, List<String>> answers(Object... pairs) {
        Map<String, List<String>> map = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], (List<String>) pairs[i + 1]);
        }
        return map;
    }

    private static List<String> lst(String... items) {
        return Arrays.asList(items);
    }

    private static String key(int row, int col) { return row + "," + col; }

    // ─── Map definitions ─────────────────────────────────────────────────────

    private GeoMap buildMap1() {
        return new GeoMap(
            "Pays - Francophone / Désert / Océan", "Tape un pays...",
                lst("Pays francophone", "Pays désertique", "Pays bordé par un océan"),
                lst("Afrique", "Europe", "Amérique du Sud"),
                Arrays.asList(R.drawable.ic_language_french, R.drawable.ic_desert, R.drawable.ic_ocean),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_europe, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("senegal","mali","cameroun","cote d'ivoire","burkina faso"),
                key(0,1), lst("france","belgique","suisse","luxembourg"),
                key(0,2), lst("guyane"),
                key(1,0), lst("algerie","libye","egypte","niger","tchad","soudan","maroc"),
                key(1,1), lst("espagne"),
                key(1,2), lst("chili","perou","argentine"),
                key(2,0), lst("senegal","maroc","namibie","afrique du sud","algerie"),
                key(2,1), lst("france","portugal","espagne","italie","norvege"),
                key(2,2), lst("bresil","argentine","chili","colombie","venezuela","perou")
            )
        );
    }

    private GeoMap buildMap2() {
        return new GeoMap(
            "Pays - Montagne / Île / Froid", "Tape un pays...",
                lst("Pays montagneux","Pays insulaire","Pays au climat froid"),
                lst("Europe","Asie","Amérique du Nord"),
                Arrays.asList(R.drawable.ic_mountain, R.drawable.ic_island, R.drawable.ic_cold),
                Arrays.asList(R.drawable.ic_europe, R.drawable.ic_asia, R.drawable.ic_north_america),
            answers(
                key(0,0), lst("suisse","autriche","andorre"),
                key(0,1), lst("nepal","bhoutan","kirghizistan","tadjikistan"),
                key(0,2), lst("canada","mexique","etats unis","guatemala"),
                key(1,0), lst("islande","irlande","malte","chypre"),
                key(1,1), lst("japon","philippines","indonesie","sri lanka"),
                key(1,2), lst("cuba","haiti","jamaique","republique dominicaine","groenland"),
                key(2,0), lst("islande","norvege","suede","finlande"),
                key(2,1), lst("mongolie","kazakhstan","russie"),
                key(2,2), lst("canada","groenland")
            )
        );
    }

    private GeoMap buildMap3() {
        return new GeoMap(
            "Pays - Équateur / Forêt / Fleuve", "Tape un pays...",
                lst("Pays traversé par l'équateur","Pays avec forêt tropicale","Pays avec un grand fleuve"),
                lst("Afrique","Asie","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_equator, R.drawable.ic_rainforest, R.drawable.ic_river),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_asia, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("gabon","congo","republique democratique du congo","ouganda","kenya","somalie"),
                key(0,1), lst("indonesie"),
                key(0,2), lst("equateur","colombie","bresil"),
                key(1,0), lst("gabon","congo","republique democratique du congo","cameroun"),
                key(1,1), lst("indonesie","malaisie","thailande","laos","cambodge"),
                key(1,2), lst("bresil","colombie","perou","venezuela","bolivie","equateur"),
                key(2,0), lst("egypte","soudan","ouganda","republique democratique du congo","nigeria"),
                key(2,1), lst("chine","inde","pakistan","bangladesh","irak","vietnam","viet nam"),
                key(2,2), lst("bresil","argentine","paraguay","colombie","perou","venezuela")
            )
        );
    }

    private GeoMap buildMap4() {
        return new GeoMap(
            "Pays - Enclavé / Petite population / Multilingue", "Tape un pays...",
                lst("Pays enclavé","Pays de moins de 10M habitants","Pays avec plusieurs langues officielles"),
                lst("Afrique","Europe","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_landlocked, R.drawable.ic_population_small, R.drawable.ic_languages),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_europe, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("mali","niger","tchad","ethiopie","ouganda","zambie","zimbabwe","botswana","lesotho","burkina faso"),
                key(0,1), lst("suisse","autriche","hongrie","slovaquie","serbie","luxembourg","andorre","liechtenstein"),
                key(0,2), lst("bolivie","paraguay"),
                key(1,0), lst("gabon","botswana","namibie","lesotho","eswatini","djibouti","maurice","seychelles"),
                key(1,1), lst("luxembourg","malte","islande","montenegro","slovenie","albanie","andorre","liechtenstein"),
                key(1,2), lst("uruguay","paraguay","guyana","suriname"),
                key(2,0), lst("cameroun","afrique du sud","zimbabwe","namibie","seychelles","maurice"),
                key(2,1), lst("belgique","suisse","luxembourg","finlande"),
                key(2,2), lst("bolivie","paraguay","perou","suriname","guyana")
            )
        );
    }

    private GeoMap buildMap5() {
        return new GeoMap(
            "Pays - Volcan / Glacier / Désert", "Tape un pays...",
                lst("Pays avec volcan actif","Pays avec glacier","Pays avec désert"),
                lst("Europe","Asie","Amérique"),
                Arrays.asList(R.drawable.ic_volcano, R.drawable.ic_glacier, R.drawable.ic_desert),
                Arrays.asList(R.drawable.ic_europe, R.drawable.ic_asia, R.drawable.ic_america),
            answers(
                key(0,0), lst("islande","italie"),
                key(0,1), lst("indonesie","japon","philippines","russie"),
                key(0,2), lst("mexique","guatemala","chili","equateur","colombie","etats unis"),
                key(1,0), lst("islande","suisse","autriche","norvege"),
                key(1,1), lst("pakistan","inde","chine","nepal","bhoutan","kirghizistan","tadjikistan","russie"),
                key(1,2), lst("canada","etats unis","argentine","chili"),
                key(2,0), lst("espagne"),
                key(2,1), lst("arabie saoudite","iran","jordanie","mongolie","chine"),
                key(2,2), lst("mexique","etats unis","chili","perou","argentine")
            )
        );
    }

    private GeoMap buildMap6() {
        return new GeoMap(
            "Pays - Arabophone / Méditerranée / Sahara", "Tape un pays...",
                lst("Pays arabophone","Pays bordé par la Méditerranée","Pays saharien"),
                lst("Afrique du Nord","Moyen-Orient","Europe"),
                Arrays.asList(R.drawable.ic_arabic, R.drawable.ic_sea, R.drawable.ic_sahara),
                Arrays.asList(R.drawable.ic_north_africa, R.drawable.ic_middle_east, R.drawable.ic_europe),
            answers(
                key(0,0), lst("maroc","algerie","tunisie","libye","egypte"),
                key(0,1), lst("arabie saoudite","jordanie","irak","syrie","liban","yemen","oman","qatar","koweit","emirats arabes unis"),
                key(0,2), lst("malte"),
                key(1,0), lst("maroc","algerie","tunisie","libye","egypte"),
                key(1,1), lst("liban","syrie","israel","turquie"),
                key(1,2), lst("espagne","france","italie","grece","croatie","montenegro","albanie","slovenie","bosnie herzegovine"),
                key(2,0), lst("maroc","algerie","tunisie","libye","egypte"),
                key(2,1), lst("arabie saoudite","jordanie"),
                key(2,2), lst("espagne")
            )
        );
    }

    private GeoMap buildMap7() {
        return new GeoMap(
            "Pays - Archipel / Tropical / Pacifique", "Tape un pays...",
                lst("Pays archipel","Pays tropical","Pays bordé par le Pacifique"),
                lst("Asie","Océanie","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_archipelago, R.drawable.ic_tropical, R.drawable.ic_pacific),
                Arrays.asList(R.drawable.ic_asia, R.drawable.ic_oceania, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("indonesie","philippines","japon"),
                key(0,1), lst("fidji","vanuatu","iles salomon","kiribati","tonga","samoa"),
                key(0,2), lst("equateur"),
                key(1,0), lst("indonesie","malaisie","philippines","thailande","viet nam","vietnam"),
                key(1,1), lst("papouasie nouvelle guinee","fidji","vanuatu","samoa"),
                key(1,2), lst("bresil","colombie","venezuela","guyana","suriname","equateur"),
                key(2,0), lst("japon","indonesie","philippines","russie"),
                key(2,1), lst("australie","nouvelle zelande","papouasie nouvelle guinee"),
                key(2,2), lst("chili","perou","equateur","colombie")
            )
        );
    }

    private GeoMap buildMap8() {
        return new GeoMap(
            "Pays - Biodiversité / Jungle / Haut relief", "Tape un pays...",
            lst("Pays à forte biodiversité","Pays avec jungle","Pays à haut relief"),
            lst("Afrique","Asie","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_biodiversity, R.drawable.ic_jungle, R.drawable.ic_highlands),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_asia, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("republique democratique du congo","cameroun","madagascar","afrique du sud"),
                key(0,1), lst("indonesie","malaisie","inde","chine","thailande"),
                key(0,2), lst("bresil","colombie","perou","equateur","bolivie","venezuela"),
                key(1,0), lst("cameroun","gabon","republique democratique du congo"),
                key(1,1), lst("indonesie","malaisie","thailande","laos","cambodge"),
                key(1,2), lst("bresil","colombie","perou","equateur","bolivie"),
                key(2,0), lst("ethiopie","maroc","lesotho"),
                key(2,1), lst("nepal","bhoutan","kirghizistan","tadjikistan"),
                key(2,2), lst("chili","perou","bolivie","equateur","colombie","argentine")
            )
        );
    }

    private GeoMap buildMap9() {
        return new GeoMap(
            "Pays - Neige / Fjords / Faible densité", "Tape un pays...",
            lst("Pays enneigé","Pays avec fjords","Pays à faible densité"),
            lst("Europe","Asie","Amérique du Nord"),
                Arrays.asList(R.drawable.ic_snow, R.drawable.ic_fjord, R.drawable.ic_density_low),
                Arrays.asList(R.drawable.ic_europe, R.drawable.ic_asia, R.drawable.ic_north_america),
            answers(
                key(0,0), lst("norvege","suede","finlande","islande"),
                key(0,1), lst("russie","mongolie"),
                key(0,2), lst("canada","groenland"),
                key(1,0), lst("norvege","islande"),
                key(1,1), lst("russie"),
                key(1,2), lst("canada","groenland"),
                key(2,0), lst("islande","norvege","suede","finlande"),
                key(2,1), lst("mongolie","kazakhstan","russie"),
                key(2,2), lst("canada","groenland")
            )
        );
    }

    private GeoMap buildMap10() {
        return new GeoMap(
            "Pays - Frontières / Littoral / Capitale peu connue", "Tape un pays...",
            lst("Pays avec beaucoup de voisins","Pays sans littoral","Pays à capitale peu connue"),
            lst("Afrique","Europe","Asie"),
                Arrays.asList(R.drawable.ic_borders_many, R.drawable.ic_landlocked, R.drawable.ic_capital_unknown),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_europe, R.drawable.ic_asia),
            answers(
                key(0,0), lst("republique democratique du congo","soudan","soudan du sud","tanzanie"),
                key(0,1), lst("allemagne","france","autriche","serbie"),
                key(0,2), lst("chine","russie","inde","iran","turquie"),
                key(1,0), lst("mali","niger","tchad","ethiopie","ouganda","zambie","botswana","lesotho"),
                key(1,1), lst("suisse","autriche","hongrie","serbie","slovaquie","tchequie"),
                key(1,2), lst("mongolie","nepal","bhoutan","laos","afghanistan","kazakhstan","ouzbekistan"),
                key(2,0), lst("djibouti","lesotho","eswatini","burundi"),
                key(2,1), lst("slovaquie","slovenie","montenegro","albanie","macedoine du nord"),
                key(2,2), lst("bhoutan","mongolie","kirghizistan","tadjikistan","laos","timor oriental")
            )
        );
    }

    private GeoMap buildMap11() {
        return new GeoMap(
            "Capitales - Côtière / Francophone / Très peuplée", "Tape une capitale...",
            lst("Capitale côtière","Capitale francophone","Capitale très peuplée"),
            lst("Afrique","Europe","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_coast_city, R.drawable.ic_language_french, R.drawable.ic_population_big),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_europe, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("dakar","tunis","tripoli","rabat","alger"),
                key(0,1), lst("lisbonne","rome","athenes","dublin","reykjavik","copenhague"),
                key(0,2), lst("lima","buenos aires","montevideo","georgetown","paramaribo"),
                key(1,0), lst("dakar","abidjan","yaounde","ouagadougou","bamako"),
                key(1,1), lst("paris","bruxelles","luxembourg"),
                key(1,2), lst("cayenne"),
                key(2,0), lst("le caire","kinshasa"),
                key(2,1), lst("londres","paris","moscou"),
                key(2,2), lst("buenos aires","lima","bogota","santiago")
            )
        );
    }

    private GeoMap buildMap12() {
        return new GeoMap(
            "Capitales - Altitude / Fleuve / Tourisme", "Tape une capitale...",
            lst("Capitale en altitude","Capitale traversée par un fleuve","Capitale touristique"),
            lst("Europe","Asie","Amérique"),
                Arrays.asList(R.drawable.ic_altitude, R.drawable.ic_river_city, R.drawable.ic_tourism),
                Arrays.asList(R.drawable.ic_europe, R.drawable.ic_asia, R.drawable.ic_america),
            answers(
                key(0,0), lst("andorre la vieille","madrid"),
                key(0,1), lst("thimphou","kathmandou"),
                key(0,2), lst("la paz","quito","mexico"),
                key(1,0), lst("paris","budapest","prague","belgrade","berlin"),
                key(1,1), lst("bangkok","hanoi","phnom penh","vientiane","bagdad"),
                key(1,2), lst("ottawa","buenos aires","washington","asuncion"),
                key(2,0), lst("paris","rome","londres","athenes","prague"),
                key(2,1), lst("tokyo","seoul","bangkok","hanoi","kuala lumpur"),
                key(2,2), lst("mexico","lima","buenos aires","washington","ottawa")
            )
        );
    }

    private GeoMap buildMap13() {
        return new GeoMap(
            "Capitales - Historique / Moderne / Méconnue", "Tape une capitale...",
            lst("Capitale historique","Capitale moderne","Capitale méconnue"),
            lst("Afrique","Asie","Europe de l'Est"),
                Arrays.asList(R.drawable.ic_old_city, R.drawable.ic_modern_city, R.drawable.ic_hidden_city),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_asia, R.drawable.ic_eastern_europe),
            answers(
                key(0,0), lst("le caire","addis abeba","fes","rabat"),
                key(0,1), lst("pekin","beijing","kyoto","hanoi","bagdad"),
                key(0,2), lst("prague","budapest","varsovie","sofia"),
                key(1,0), lst("abuja","yaounde"),
                key(1,1), lst("singapour","seoul","tokyo","astana","nouakchott"),
                key(1,2), lst("astana","bratislava"),
                key(2,0), lst("gaborone","maseru","mbabane","bujumbura"),
                key(2,1), lst("thimphou","dili","bandar seri begawan","vientiane"),
                key(2,2), lst("bratislava","chisinau","skopje","tirana","podgorica")
            )
        );
    }

    private GeoMap buildMap14() {
        return new GeoMap(
            "Capitales - Désert / Montagne / Mer", "Tape une capitale...",
            lst("Capitale proche du désert","Capitale de montagne","Capitale maritime"),
            lst("Afrique","Asie","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_desert_city, R.drawable.ic_mountain_city, R.drawable.ic_sea_city),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_asia, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("nouakchott","niamey","n djamena","tripoli","alger"),
                key(0,1), lst("riyad","amman","bagdad"),
                key(0,2), lst("lima"),
                key(1,0), lst("addis abeba","maseru"),
                key(1,1), lst("thimphou","kathmandou"),
                key(1,2), lst("quito","la paz"),
                key(2,0), lst("dakar","tunis","tripoli","rabat"),
                key(2,1), lst("manille","tokyo","djakarta","jakarta"),
                key(2,2), lst("lima","buenos aires","montevideo","georgetown","paramaribo")
            )
        );
    }

    private GeoMap buildMap15() {
        return new GeoMap(
            "Capitales - Religion / Politique / Culture", "Tape une capitale...",
            lst("Capitale religieuse","Capitale politique forte","Capitale culturelle"),
            lst("Europe","Moyen-Orient","Asie"),
                Arrays.asList(R.drawable.ic_religion, R.drawable.ic_government, R.drawable.ic_culture),
                Arrays.asList(R.drawable.ic_europe, R.drawable.ic_middle_east, R.drawable.ic_asia),
            answers(
                key(0,0), lst("rome","vatican"),
                key(0,1), lst("jerusalem","la mecque","riyad"),
                key(0,2), lst("varanasi","thimphou"),
                key(1,0), lst("bruxelles","berlin","paris","londres"),
                key(1,1), lst("ankara","bagdad","amman","riyad"),
                key(1,2), lst("pekin","beijing","tokyo","seoul","new delhi"),
                key(2,0), lst("paris","vienna","vienne","prague","budapest"),
                key(2,1), lst("istanbul","jerusalem"),
                key(2,2), lst("kyoto","tokyo","hanoi","seoul")
            )
        );
    }

    private GeoMap buildMap16() {
        return new GeoMap(
            "Monuments - Antique / Religieux / Touristique", "Tape un monument...",
            lst("Monument antique","Monument religieux","Monument touristique"),
            lst("Afrique","Europe","Asie"),
                Arrays.asList(R.drawable.ic_ancient, R.drawable.ic_religious, R.drawable.ic_touristic),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_europe, R.drawable.ic_asia),
            answers(
                key(0,0), lst("pyramides de gizeh","sphinx"),
                key(0,1), lst("colisee","parthenon","acropole"),
                key(0,2), lst("petra","muraille de chine"),
                key(1,0), lst("mosquee hassan ii"),
                key(1,1), lst("basilique saint pierre","sagrada familia","notre dame"),
                key(1,2), lst("taj mahal","angkor wat","borobudur"),
                key(2,0), lst("pyramides de gizeh","mosquee hassan ii"),
                key(2,1), lst("tour eiffel","big ben","colisee"),
                key(2,2), lst("taj mahal","muraille de chine","angkor wat")
            )
        );
    }

    private GeoMap buildMap17() {
        return new GeoMap(
            "Monuments - Pierre / Eau / Hauteur", "Tape un monument...",
            lst("Monument en pierre","Monument lié à l'eau","Monument très haut"),
            lst("Europe","Asie","Amérique"),
                Arrays.asList(R.drawable.ic_stone, R.drawable.ic_water, R.drawable.ic_tower),
                Arrays.asList(R.drawable.ic_europe, R.drawable.ic_asia, R.drawable.ic_america),
            answers(
                key(0,0), lst("colisee","parthenon"),
                key(0,1), lst("petra","muraille de chine","angkor wat"),
                key(0,2), lst("machu picchu","chichen itza"),
                key(1,0), lst("fontaine de trevi"),
                key(1,1), lst("bateau de dubai","marina bay sands"),
                key(1,2), lst("statue de la liberte","chutes du niagara"),
                key(2,0), lst("tour eiffel","big ben"),
                key(2,1), lst("burj khalifa","taipei 101","tokyo skytree"),
                key(2,2), lst("empire state building","cn tower")
            )
        );
    }

    private GeoMap buildMap18() {
        return new GeoMap(
            "Monuments - Royauté / Guerre / Spiritualité", "Tape un monument...",
            lst("Monument royal","Monument militaire","Monument spirituel"),
            lst("Afrique","Europe","Asie"),
                Arrays.asList(R.drawable.ic_crown, R.drawable.ic_war_history, R.drawable.ic_spiritual),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_europe, R.drawable.ic_asia),
            answers(
                key(0,0), lst("palais royal de fes"),
                key(0,1), lst("buckingham palace","versailles"),
                key(0,2), lst("palais imperial de tokyo","cite interdite"),
                key(1,0), lst("fort jesus"),
                key(1,1), lst("tour de londres","forteresse de brest"),
                key(1,2), lst("fort rouge","chateau d osaka"),
                key(2,0), lst("mosquee hassan ii"),
                key(2,1), lst("basilique saint pierre","notre dame"),
                key(2,2), lst("taj mahal","angkor wat","borobudur")
            )
        );
    }

    private GeoMap buildMap19() {
        return new GeoMap(
            "UNESCO - Naturel / Historique / Religieux", "Tape un site UNESCO...",
            lst("Site naturel","Site historique","Site religieux"),
            lst("Afrique","Europe","Asie"),
                Arrays.asList(R.drawable.ic_nature_site, R.drawable.ic_history_site, R.drawable.ic_religious_site),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_europe, R.drawable.ic_asia),
            answers(
                key(0,0), lst("kilimandjaro","delta de l okavango"),
                key(0,1), lst("fjords de l ouest","dolomites"),
                key(0,2), lst("baie d ha long","mont fuji"),
                key(1,0), lst("memphis","goree"),
                key(1,1), lst("acropole","centre historique de rome","versailles"),
                key(1,2), lst("petra","muraille de chine","kyoto"),
                key(2,0), lst("mosquee hassan ii","eglises de lalibela"),
                key(2,1), lst("vatican","sagrada familia"),
                key(2,2), lst("angkor wat","taj mahal","borobudur")
            )
        );
    }

    private GeoMap buildMap20() {
        return new GeoMap(
            "Relief - Désert / Montagne / Forêt", "Tape un lieu géographique...",
            lst("Grand désert","Grande montagne","Grande forêt"),
            lst("Afrique","Asie","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_desert, R.drawable.ic_mountain, R.drawable.ic_forest),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_asia, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("sahara","kalahari","namib"),
                key(0,1), lst("gobi","thar","desert d arabie"),
                key(0,2), lst("atacama"),
                key(1,0), lst("kilimandjaro","atlas","mont kenya"),
                key(1,1), lst("everest","himalaya","fuji"),
                key(1,2), lst("andes","aconcagua"),
                key(2,0), lst("foret du bassin du congo"),
                key(2,1), lst("foret de bornéo"),
                key(2,2), lst("amazone","foret amazonienne")
            )
        );
    }

    private GeoMap buildMap21() {
        return new GeoMap(
            "Eaux du monde - Fleuve / Lac / Mer", "Tape un nom géographique...",
            lst("Grand fleuve","Grand lac","Mer célèbre"),
            lst("Afrique","Europe","Asie"),
                Arrays.asList(R.drawable.ic_river, R.drawable.ic_lake, R.drawable.ic_sea),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_europe, R.drawable.ic_asia),
            answers(
                key(0,0), lst("nil","congo","niger","zambeze"),
                key(0,1), lst("danube","volga","rhin"),
                key(0,2), lst("yangtse","mekong","gange","indus"),
                key(1,0), lst("victoria","tanganyika","malawi"),
                key(1,1), lst("ladoga","geneve","balaton"),
                key(1,2), lst("baikal","mer d aral","issyk kul"),
                key(2,0), lst("mer rouge","mediterranee"),
                key(2,1), lst("mer du nord","mediterranee","mer noire","mer baltique"),
                key(2,2), lst("mer de chine","mer du japon","mer d arabie")
            )
        );
    }

    private GeoMap buildMap22() {
        return new GeoMap(
            "Îles - Volcanique / Touristique / Grande taille", "Tape une île...",
            lst("Île volcanique","Île touristique","Grande île"),
            lst("Europe","Asie","Océanie"),
                Arrays.asList(R.drawable.ic_volcanic_island, R.drawable.ic_island_tourism, R.drawable.ic_big_island),
                Arrays.asList(R.drawable.ic_europe, R.drawable.ic_asia, R.drawable.ic_oceania),
            answers(
                key(0,0), lst("islande","santorin"),
                key(0,1), lst("java","honshu","sumatra","bali"),
                key(0,2), lst("nouvelle zelande","vanuatu"),
                key(1,0), lst("crete","sardaigne","majorque","sicile"),
                key(1,1), lst("bali","phuket","boracay"),
                key(1,2), lst("fidji","tahiti","samoa"),
                key(2,0), lst("grande bretagne","islande","irlande"),
                key(2,1), lst("bornéo","sumatra","honshu"),
                key(2,2), lst("nouvelle guinee","nouvelle zelande")
            )
        );
    }

    private GeoMap buildMap23() {
        return new GeoMap(
            "Drapeaux - Étoile / Croissant / Tricolore", "Tape un pays...",
            lst("Drapeau avec étoile","Drapeau avec croissant","Drapeau tricolore"),
            lst("Afrique","Asie","Europe"),
                Arrays.asList(R.drawable.ic_flag_star, R.drawable.ic_flag_crescent, R.drawable.ic_flag_tricolor),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_asia, R.drawable.ic_europe),
            answers(
                key(0,0), lst("ghana","maroc","cameroun","senegal"),
                key(0,1), lst("chine","vietnam","coree du nord"),
                key(0,2), lst("turquie"),
                key(1,0), lst("tunisie","algerie","mauritanie","libye"),
                key(1,1), lst("pakistan","malaisie","ouzbekistan"),
                key(1,2), lst("turquie"),
                key(2,0), lst("mali","guinee","cote d'ivoire","senegal"),
                key(2,1), lst("iran","inde"),
                key(2,2), lst("france","italie","irlande","roumanie")
            )
        );
    }

    private GeoMap buildMap24() {
        return new GeoMap(
            "Climat - Tropical / Tempéré / Aride", "Tape un pays...",
            lst("Climat tropical","Climat tempéré","Climat aride"),
            lst("Afrique","Asie","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_tropical, R.drawable.ic_temperate, R.drawable.ic_arid),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_asia, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("cameroun","gabon","republique democratique du congo","cote d'ivoire"),
                key(0,1), lst("indonesie","malaisie","thailande","philippines"),
                key(0,2), lst("bresil","colombie","venezuela","guyana","suriname"),
                key(1,0), lst("afrique du sud","maroc"),
                key(1,1), lst("chine","japon","coree du sud"),
                key(1,2), lst("argentine","uruguay","chili"),
                key(2,0), lst("algerie","libye","egypte","niger","tchad","namibie"),
                key(2,1), lst("arabie saoudite","iran","jordanie","mongolie"),
                key(2,2), lst("chili","perou","argentine")
            )
        );
    }

    private GeoMap buildMap25() {
        return new GeoMap(
            "Expert - Équateur / Volcan / Multilingue", "Tape un pays...",
            lst("Pays traversé par l'équateur","Pays avec volcan actif","Pays multilingue"),
            lst("Afrique","Asie","Amérique du Sud"),
                Arrays.asList(R.drawable.ic_equator, R.drawable.ic_volcano, R.drawable.ic_languages),
                Arrays.asList(R.drawable.ic_africa, R.drawable.ic_asia, R.drawable.ic_south_america),
            answers(
                key(0,0), lst("gabon","congo","republique democratique du congo","ouganda","kenya","somalie"),
                key(0,1), lst("indonesie"),
                key(0,2), lst("equateur","colombie","bresil"),
                key(1,0), lst("republique democratique du congo","ethiopie","cameroun"),
                key(1,1), lst("indonesie","japon","philippines"),
                key(1,2), lst("chili","equateur","colombie"),
                key(2,0), lst("cameroun","afrique du sud","seychelles"),
                key(2,1), lst("inde","singapour","malaisie"),
                key(2,2), lst("bolivie","paraguay","perou","suriname","guyana")
            )
        );
    }

    // ─── List of all maps ────────────────────────────────────────────────────

    private List<GeoMap> allMaps;

    private void buildAllMaps() {
        allMaps = new ArrayList<>();
        allMaps.add(buildMap1());  allMaps.add(buildMap2());  allMaps.add(buildMap3());
        allMaps.add(buildMap4());  allMaps.add(buildMap5());  allMaps.add(buildMap6());
        allMaps.add(buildMap7());  allMaps.add(buildMap8());  allMaps.add(buildMap9());
        allMaps.add(buildMap10()); allMaps.add(buildMap11()); allMaps.add(buildMap12());
        allMaps.add(buildMap13()); allMaps.add(buildMap14()); allMaps.add(buildMap15());
        allMaps.add(buildMap16()); allMaps.add(buildMap17()); allMaps.add(buildMap18());
        allMaps.add(buildMap19()); allMaps.add(buildMap20()); allMaps.add(buildMap21());
        allMaps.add(buildMap22()); allMaps.add(buildMap23()); allMaps.add(buildMap24());
        allMaps.add(buildMap25());
    }

    // ─── Lifecycle ───────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_geo_bingo);
        for (int i = 0; i < GRID_SIZE; i++)
            for (int j = 0; j < GRID_SIZE; j++) {
                board[i][j] = "";
                ownerBoard[i][j] = "";
            }
        playerXName = getIntent().getStringExtra("PLAYER_X") != null
            ? getIntent().getStringExtra("PLAYER_X") : "Joueur X";
        playerOName = getIntent().getStringExtra("PLAYER_O") != null
            ? getIntent().getStringExtra("PLAYER_O") : "Joueur O";

        buildAllMaps();
        initViews();
        loadRandomMap();
        setupGrid();
        setupListeners();
        updateUI(null);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                saveGeoMatchIfNeeded();
                finish();
            }
        });
    }

    private void initViews() {
        tvMapName   = findViewById(R.id.tvMapName);
        tvTourGeo   = findViewById(R.id.tvTourGeo);
        tvGeoScoreX = findViewById(R.id.tvGeoScoreX);
        tvGeoScoreO = findViewById(R.id.tvGeoScoreO);
        tvGeoPoints = findViewById(R.id.tvGeoPoints);
        etReponse   = findViewById(R.id.etReponse);
        btnValider  = findViewById(R.id.btnValider);
        btnNewMap   = findViewById(R.id.btnNewMap);
        geoGrid     = findViewById(R.id.geoGrid);
        etReponse.setInputType(InputType.TYPE_CLASS_TEXT);
    }

    private void setupListeners() {
        btnNewMap.setOnClickListener(v -> {
            saveGeoMatchIfNeeded();
            resetBoard(true);
            loadRandomMap();
            setupGrid();
            updateUI(null);
            showGameSnackbar("\uD83C\uDFB2 Nouvelle map");
        });
    }

    private void loadRandomMap() {
        if (allMaps == null || allMaps.isEmpty()) {
            buildAllMaps();
        }
        int newIndex;
        Random rnd = new Random();
        do {
            newIndex = rnd.nextInt(allMaps.size());
        } while (allMaps.size() > 1 && newIndex == lastMapIndex);
        lastMapIndex = newIndex;
        currentMap = allMaps.get(newIndex);
    }

    private void setupGrid() {
        if (currentMap == null) {
            loadRandomMap();
            if (currentMap == null) return;
        }
        geoGrid.removeAllViews();
        geoGrid.setRowCount(GRID_SIZE + 1);
        geoGrid.setColumnCount(GRID_SIZE + 1);

        int totalColumns = GRID_SIZE + 1;
        int cellSize = (int) (getResources().getDisplayMetrics().widthPixels * 0.92 / totalColumns);

        for (int row = 0; row <= GRID_SIZE; row++) {
            for (int col = 0; col <= GRID_SIZE; col++) {
                if (row == 0 && col == 0) {
                    TextView corner = new TextView(this);
                    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                    lp.width = cellSize; lp.height = cellSize;
                    lp.setMargins(6,6,6,6);
                    corner.setLayoutParams(lp);
                    corner.setText("🌍");
                    corner.setTextSize(20f);
                    corner.setTextColor(Color.WHITE);
                    corner.setGravity(Gravity.CENTER);
                    corner.setBackgroundColor(Color.TRANSPARENT);
                    geoGrid.addView(corner);

                } else if (row == 0) {
                    ImageView iv = new ImageView(this);
                    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                    lp.width = cellSize; lp.height = cellSize;
                    lp.setMargins(6,6,6,6);
                    iv.setLayoutParams(lp);
                    iv.setPadding(14,14,14,14);
                    iv.setImageResource(currentMap.colImages.get(col - 1));
                    iv.setBackgroundColor(Color.parseColor("#3B2F63"));
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    iv.setContentDescription(currentMap.colCriteria.get(col - 1));
                    geoGrid.addView(iv);

                } else if (col == 0) {
                    ImageView iv = new ImageView(this);
                    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                    lp.width = cellSize; lp.height = cellSize;
                    lp.setMargins(6,6,6,6);
                    iv.setLayoutParams(lp);
                    iv.setPadding(14,14,14,14);
                    iv.setImageResource(currentMap.rowImages.get(row - 1));
                    iv.setBackgroundColor(Color.parseColor("#3B2F63"));
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    iv.setContentDescription(currentMap.rowCriteria.get(row - 1));
                    geoGrid.addView(iv);

                } else {
                    final int r = row - 1, c = col - 1;
                    TextView cell = new TextView(this);
                    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                    lp.width = cellSize; lp.height = cellSize;
                    lp.setMargins(6,6,6,6);
                    cell.setLayoutParams(lp);
                    cell.setText("?");
                    cell.setTextSize(22f);
                    cell.setGravity(Gravity.CENTER);
                    cell.setBackground(ContextCompat.getDrawable(this, R.drawable.cell_geo_background));
                    cell.setTextColor(Color.LTGRAY);
                    cell.setOnClickListener(v -> onCellClicked(cell, r, c));
                    cell.setOnLongClickListener(v -> {
                        Toast.makeText(this,
                            "Indice : " + currentMap.rowCriteria.get(r) + " + " + currentMap.colCriteria.get(c),
                            Toast.LENGTH_LONG).show();
                        return true;
                    });
                    geoGrid.addView(cell);
                }
            }
        }

        tvMapName.setText("Map : " + currentMap.name);
        etReponse.setHint(currentMap.answerHint);
    }

    private void onCellClicked(TextView cell, int row, int col) {
        try {
            if (!board[row][col].isEmpty() || matchRecorded) {
                if (!board[row][col].isEmpty()) showGameSnackbar("Déjà remplie");
                return;
            }

            View view = getLayoutInflater().inflate(R.layout.dialog_input, null);
            EditText input = view.findViewById(R.id.dialogInput);
            TextView titleTv = view.findViewById(R.id.dialogTitle);
            TextView criteriaTv = view.findViewById(R.id.dialogCriteria);
            Button btnConfirm = view.findViewById(R.id.btnConfirm);
            Button btnCancel = view.findViewById(R.id.btnCancel);

            titleTv.setText("🌍 Ta réponse");
            criteriaTv.setText(currentMap.rowCriteria.get(row) + " + " + currentMap.colCriteria.get(col));

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setView(view).setCancelable(false).create();
            // Évite la transparence problématique
            // dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            btnConfirm.setOnClickListener(v -> {
                String reponse = normalize(input.getText().toString());
                if (reponse.isEmpty()) {
                    showGameSnackbar("Réponse vide");
                    return;
                }

                String key = key(row, col);
                List<String> accepted = currentMap.correctAnswers.get(key);
                if (accepted == null) {
                    accepted = new ArrayList<>();
                    showGameSnackbar("Erreur : aucune réponse définie pour cette case");
                    dialog.dismiss();
                    return;
                }

                if (accepted.contains(reponse)) {
                    board[row][col] = reponse;
                    ownerBoard[row][col] = currentPlayer;
                    cell.setText(currentPlayer);
                    cell.setTextSize(28f);
                    cell.setTextColor(currentPlayer.equals("X")
                            ? Color.parseColor("#FF6B9D") : Color.parseColor("#4ECDC4"));

                    int gained = countNewBingosForPlayer(currentPlayer);
                    if (gained > 0) {
                        if (currentPlayer.equals("X")) scoreX += gained;
                        else scoreO += gained;
                    }

                    dialog.dismiss();
                    finalizeIfNeeded();
                    if (matchRecorded) return;

                    currentPlayer = currentPlayer.equals("X") ? "O" : "X";
                    updateUI(null);
                    showGameSnackbar("Bonne réponse");
                } else {
                    dialog.dismiss();
                    showGameSnackbar("Mauvaise réponse ! tour perdu");
                    currentPlayer = currentPlayer.equals("X") ? "O" : "X";
                    updateUI(null);
                }
            });

            btnCancel.setOnClickListener(v -> dialog.dismiss());
            dialog.show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void finalizeIfNeeded() {
        if (!isBoardFull() || matchRecorded) return;

        String winner = scoreX > scoreO ? "X" : (scoreO > scoreX ? "O" : null);
        try {
            GameStatsManager.recordMatch(this, "geo_bingo", playerXName, playerOName, winner);
        } catch (Exception e) {
            e.printStackTrace();
            // Ne pas planter le jeu
        }
        matchRecorded = true;

        String message;
        if ("X".equals(winner)) message = "🏆 " + playerXName + " a gagné !";
        else if ("O".equals(winner)) message = "🏆 " + playerOName + " a gagné !";
        else message = "🤝 Égalité !";

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        updateUI(message);
    }
    private int countNewBingosForPlayer(String player) {
        int total = 0;
        for (int r = 0; r < GRID_SIZE; r++) {
            boolean rowOk = true;
            for (int c = 0; c < GRID_SIZE; c++) if (!player.equals(ownerBoard[r][c])) { rowOk = false; break; }
            if (rowOk) total++;
        }
        for (int c = 0; c < GRID_SIZE; c++) {
            boolean colOk = true;
            for (int r = 0; r < GRID_SIZE; r++) if (!player.equals(ownerBoard[r][c])) { colOk = false; break; }
            if (colOk) total++;
        }
        int already = player.equals("X") ? scoreX : scoreO;
        return Math.max(0, total - already);
    }

    private boolean isBoardFull() {
        for (int i = 0; i < GRID_SIZE; i++)
            for (int j = 0; j < GRID_SIZE; j++)
                if (board[i][j].isEmpty()) return false;
        return true;
    }

    private boolean hasAnyMove() {
        for (int i = 0; i < GRID_SIZE; i++)
            for (int j = 0; j < GRID_SIZE; j++)
                if (!board[i][j].isEmpty()) return true;
        return false;
    }

    private void saveGeoMatchIfNeeded() {
        if (matchRecorded || !hasAnyMove()) return;
        String winner = scoreX > scoreO ? "X" : (scoreO > scoreX ? "O" : null);
        GameStatsManager.recordMatch(this, "geo_bingo", playerXName, playerOName, winner);
        matchRecorded = true;
    }

    private void showGameSnackbar(String message) {
        Snackbar snackbar = Snackbar.make(
            findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT);
        android.view.View v = snackbar.getView();
        v.setBackgroundResource(R.drawable.snackbar_bg);
        v.setPadding(24, 16, 24, 16);
        TextView tv = v.findViewById(com.google.android.material.R.id.snackbar_text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(16f);
        snackbar.show();
    }

    private void resetBoard(boolean fullReset) {
        for (int i = 0; i < GRID_SIZE; i++)
            for (int j = 0; j < GRID_SIZE; j++) {
                board[i][j] = "";      // ← était null avant
                ownerBoard[i][j] = ""; // ← était null avant
            }
        currentPlayer = "X";
        matchRecorded = false;
        if (fullReset) {
            scoreX = 0;
            scoreO = 0;
        }
    }

    private void updateUI(String customTour) {
        if (customTour != null) {
            tvTourGeo.setText(customTour);
        } else {
            tvTourGeo.setText(currentPlayer.equals("X")
                    ? "Tour de " + playerXName
                    : "Tour de " + playerOName);
        }
        tvGeoScoreX.setText(String.valueOf(scoreX));
        tvGeoScoreO.setText(String.valueOf(scoreO));
        tvGeoPoints.setText(String.valueOf(scoreX + scoreO));
        if (currentMap != null) {
            tvMapName.setText("Map : " + currentMap.name);
            etReponse.setHint(currentMap.answerHint);
        }
    }

    private String normalize(String text) {
        String noAccent = Normalizer.normalize(text.trim().toLowerCase(), Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return noAccent.replace("\u2019", "'").replaceAll("\\s+", " ");
    }
}
