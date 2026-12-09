package com.leafvibe.leafgeologie

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

private val LeafGreen = Color(0xFF2F855A)
private val LeafDeep = Color(0xFF10251D)
private val LeafMint = Color(0xFFE7F3EA)

private data class FieldSample(val name: String, val place: String, val date: String, val details: String)

data class Mineral(
    val id: String, val name: String, val formula: String, val family: String,
    val color: String, val hardness: Float, val luster: String,
    val density: String, val streak: String, val cleavage: String, val description: String
)

private val minerals = listOf(
    Mineral("quartz","Quartz","SiO₂","Silicates","Incolore, blanc ou varié",7f,"Vitreux","2,65","Blanche","Aucun clivage net","Minéral très courant, présent dans de nombreuses roches."),
    Mineral("calcite","Calcite","CaCO₃","Carbonates","Blanc, incolore ou varié",3f,"Vitreux à nacré","2,71","Blanche","Trois directions rhomboédriques","La calcite réagit à l'acide dilué et constitue une grande partie des calcaires."),
    Mineral("feldspath","Feldspath","KAlSi₃O₈","Silicates","Blanc, rose ou gris",6f,"Vitreux","2,55–2,76","Blanche","Deux directions proches de 90°","Famille majeure des roches magmatiques, notamment du granite."),
    Mineral("mica","Muscovite (mica)","KAl₂(AlSi₃O₁₀)(OH)₂","Silicates","Incolore à brun clair",2.5f,"Nacré","2,8–2,9","Blanche","Un clivage parfait en feuillets","Le mica se sépare en fines feuilles flexibles et brillantes."),
    Mineral("gypsum","Gypse","CaSO₄·2H₂O","Sulfates","Blanc, incolore ou gris",2f,"Vitreux à soyeux","2,3","Blanche","Un clivage parfait","Minéral tendre utilisé notamment dans la fabrication du plâtre."),
    Mineral("halite","Halite","NaCl","Halogénures","Incolore ou blanc",2.5f,"Vitreux","2,17","Blanche","Trois directions à 90°","La halite est le sel gemme. Elle forme des cristaux cubiques."),
    Mineral("fluorite","Fluorite","CaF₂","Halogénures","Violet, vert, jaune ou incolore",4f,"Vitreux","3,18","Blanche","Quatre directions parfaites","La fluorite présente souvent des couleurs variées et une fluorescence sous UV."),
    Mineral("hematite","Hématite","Fe₂O₃","Oxydes","Gris acier à rouge brun",5.5f,"Métallique à terreux","5,3","Rouge brun","Aucun clivage","Important minerai de fer. Sa trace rouge brun est caractéristique."),
    Mineral("pyrite","Pyrite","FeS₂","Sulfures","Jaune laiton",6.5f,"Métallique","5,0","Noire verdâtre","Faible ou indistinct","Souvent appelée or des fous, elle forme fréquemment des cristaux cubiques."),
    Mineral("olivine","Olivine","(Mg,Fe)₂SiO₄","Silicates","Vert olive",6.5f,"Vitreux","3,2–4,4","Blanche","Faible","Minéral fréquent dans certaines roches du manteau et les basaltes."),

    Mineral("amethyst","Améthyste","SiO₂","Silicates","Violet",7f,"Vitreux","2,65","Blanche","Aucun clivage net","Variété violette du quartz."),
    Mineral("magnetite","Magnétite","Fe₃O₄","Oxydes","Noir",6f,"Métallique","5,2","Noire","Imparfait","Oxyde de fer souvent magnétique."),
    Mineral("biotite","Biotite","K(Mg,Fe)₃AlSi₃O₁₀(OH)₂","Silicates","Brun foncé à noir",3f,"Vitreux à nacré","2,8–3,4","Blanche à grise","Un clivage parfait","Mica sombre fréquent dans les granites et gneiss."),
    Mineral("corundum","Corindon","Al₂O₃","Oxydes","Variable",9f,"Adamantin à vitreux","4,0","Blanche","Aucun","Minéral très dur ; rubis et saphir en sont des variétés gemmes."),
    Mineral("diamond","Diamant","C","Éléments natifs","Incolore ou varié",10f,"Adamantin","3,52","Variable","Parfait octaédrique","Carbone cristallisé, référence de dureté maximale."),
    Mineral("dolomite","Dolomite","CaMg(CO₃)₂","Carbonates","Blanc, rose ou gris",3.5f,"Vitreux à nacré","2,85","Blanche","Rhomboédrique","Carbonate fréquent dans les dolomies."),
    Mineral("apatite","Apatite","Ca₅(PO₄)₃(F,Cl,OH)","Phosphates","Vert, bleu ou brun",5f,"Vitreux","3,2","Blanche","Imparfait","Minéral phosphate présent dans de nombreuses roches."),
    Mineral("sulfur","Soufre natif","S","Éléments natifs","Jaune",2f,"Résineux","2,1","Blanche à jaune pâle","Imparfait","Élément natif associé notamment aux environnements volcaniques."),
    Mineral("tourmaline","Tourmaline","Groupe de silicates","Silicates","Noir, vert, rose",7f,"Vitreux","3,0–3,3","Blanche","Indistinct","Groupe de silicates aux compositions et couleurs variées."),
    Mineral("garnet","Grenat","Groupe de silicates","Silicates","Rouge, brun, vert",7f,"Vitreux","3,5–4,3","Blanche","Aucun","Groupe de minéraux fréquent dans les roches métamorphiques."),
    Mineral("granite","Granite","Quartz + feldspaths + micas","Roches magmatiques","Clair, moucheté",0f,"Granulaire","—","—","—","Roche plutonique à gros cristaux, refroidie lentement en profondeur."),
    Mineral("basalt","Basalte","Plagioclase + pyroxène ± olivine","Roches magmatiques","Gris foncé à noir",0f,"Fin","—","—","—","Roche volcanique sombre à grains généralement très fins."),
    Mineral("obsidian","Obsidienne","Verre volcanique","Roches magmatiques","Noir, brun ou vert",0f,"Vitreux","—","—","—","Verre naturel issu du refroidissement rapide d'une lave."),
    Mineral("pumice","Pierre ponce","Verre volcanique vésiculaire","Roches magmatiques","Claire",0f,"Poreux","Faible","—","—","Roche volcanique très poreuse, parfois assez légère pour flotter."),
    Mineral("limestone","Calcaire","Principalement CaCO₃","Roches sédimentaires","Blanc, beige ou gris",0f,"Variable","—","—","—","Roche carbonatée souvent constituée de calcite et de fossiles."),
    Mineral("sandstone","Grès","Grains de sable cimentés","Roches sédimentaires","Beige, rouge ou gris",0f,"Granulaire","—","—","—","Roche détritique composée de grains de sable consolidés."),
    Mineral("conglomerate","Conglomérat","Galets et matrice","Roches sédimentaires","Variable",0f,"Granulaire","—","—","—","Roche sédimentaire contenant des éléments arrondis cimentés."),
    Mineral("gneiss","Gneiss","Quartz, feldspaths, micas","Roches métamorphiques","Rubané clair et sombre",0f,"Rubané","—","—","—","Roche métamorphique montrant souvent une alternance de bandes minérales."),
    Mineral("marble","Marbre","Calcite ou dolomite","Roches métamorphiques","Blanc ou veiné",0f,"Cristallin","—","—","—","Roche issue du métamorphisme d'un calcaire ou d'une dolomie."),
    Mineral("slate","Ardoise","Minéraux très fins","Roches métamorphiques","Gris, noir, vert",0f,"Mat","—","—","—","Roche métamorphique à débit planaire en plaques fines."),
    Mineral("ammonite","Ammonite","Coquille fossilisée","Fossiles","Brun, beige ou gris",0f,"Fossile","—","—","—","Mollusque marin à coquille enroulée, très utile en biostratigraphie."),
    Mineral("trilobite","Trilobite","Exosquelette fossilisé","Fossiles","Brun ou gris",0f,"Fossile","—","—","—","Arthropode marin disparu, caractéristique du Paléozoïque."),
    Mineral("belemnite","Bélemnite","Rostre interne","Fossiles","Brun clair",0f,"Fossile","—","—","—","Céphalopode marin du Mésozoïque dont le rostre est allongé."),
    Mineral("petrified_wood","Bois pétrifié","Silice remplaçant le bois","Fossiles","Brun, rouge ou multicolore",0f,"Fossile","—","—","—","Bois fossilisé dont les structures peuvent rester visibles."),
    Mineral("nummulite","Nummulite","Test calcaire","Fossiles","Crème à brun",0f,"Fossile","—","—","—","Grand foraminifère marin à test souvent discoïde."),
    Mineral("fern_fossil","Fougère fossile","Empreinte végétale","Fossiles","Noir sur roche claire",0f,"Fossile","—","—","—","Empreinte de fronde végétale conservée dans une roche sédimentaire."),
    Mineral("pyroxene","Pyroxène","Groupe de silicates","Silicates","Vert foncé à noir",5.5f,"Vitreux","3,2–3,6","Grise à verdâtre","Deux directions presque à 90°","Famille de silicates ferromagnésiens fréquente dans les basaltes et les gabbros."),
    Mineral("amphibole","Hornblende (amphibole)","Groupe de silicates","Silicates","Noir à vert sombre",5.5f,"Vitreux","3,0–3,5","Grise","Deux directions à environ 56° et 124°","Minéral courant des roches magmatiques et métamorphiques."),
    Mineral("kaolinite","Kaolinite","Al₂Si₂O₅(OH)₄","Silicates","Blanc à crème",2f,"Terreux à mat","2,6","Blanche","Un clivage parfait","Minéral argileux issu notamment de l’altération des feldspaths."),
    Mineral("talc","Talc","Mg₃Si₄O₁₀(OH)₂","Silicates","Blanc, vert pâle",1f,"Nacré à gras","2,7–2,8","Blanche","Un clivage parfait","Minéral le plus tendre de l’échelle de Mohs ; toucher souvent savonneux."),
    Mineral("barite","Barytine","BaSO₄","Sulfates","Blanc, jaune, bleu",3f,"Vitreux à nacré","4,5","Blanche","Parfait","Sulfate dense utilisé notamment comme source de baryum."),
    Mineral("aragonite","Aragonite","CaCO₃","Carbonates","Blanc, brun ou coloré",3.5f,"Vitreux","2,9","Blanche","Distinct","Autre forme cristalline du carbonate de calcium, présente dans certaines coquilles."),
    Mineral("rhyolite","Rhyolite","Quartz + feldspaths","Roches magmatiques","Claire, rosée ou grise",0f,"Fin à porphyrique","—","—","—","Roche volcanique riche en silice, équivalent volcanique du granite."),
    Mineral("andesite","Andésite","Plagioclase + amphibole/pyroxène","Roches magmatiques","Grise",0f,"Fin à porphyrique","—","—","—","Roche volcanique intermédiaire fréquente dans les arcs volcaniques."),
    Mineral("schist","Schiste","Micas + quartz ± autres minéraux","Roches métamorphiques","Gris, vert ou brun",0f,"Feuilleté","—","—","—","Roche métamorphique présentant une schistosité et souvent riche en micas."),
    Mineral("quartzite","Quartzite","Quartz","Roches métamorphiques","Blanc, gris ou rose",0f,"Granulaire à vitreux","—","—","—","Roche métamorphique très dure issue généralement d’un grès quartzique."),
    Mineral("sea_urchin_fossil","Oursin fossile","Test et radioles fossilisés","Fossiles","Crème, brun ou gris",0f,"Fossile","—","—","—","Échinoderme marin dont le test globuleux peut être conservé dans les sédiments.")

)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LeafGeologieApp(intent?.getStringExtra(Intent.EXTRA_TEXT).orEmpty()) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeafGeologieApp(incomingText: String = "") {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("leaf_geologie", 0) }
    var favorites by remember { mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()) }
    var notes by remember { mutableStateOf(prefs.getString("notes", "") ?: "") }
    var sampleName by remember { mutableStateOf("") }
    var samplePlace by remember { mutableStateOf("") }
    var sampleDetails by remember { mutableStateOf("") }
    var samples by remember { mutableStateOf(runCatching { val a = JSONArray(prefs.getString("samples", "[]") ?: "[]"); (0 until a.length()).map { i -> a.getJSONObject(i).let { FieldSample(it.optString("name"), it.optString("place"), it.optString("date"), it.optString("details")) } } }.getOrDefault(emptyList())) }
    var search by remember { mutableStateOf(incomingText) }
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Mineral?>(null) }
    var maxHardness by remember { mutableFloatStateOf(10f) }
    var family by remember { mutableStateOf("Toutes") }
    val families = listOf("Toutes", "Silicates", "Carbonates", "Oxydes", "Sulfates", "Sulfures", "Halogénures", "Phosphates", "Éléments natifs", "Roches magmatiques", "Roches sédimentaires", "Roches métamorphiques", "Fossiles")
    val visible = minerals.filter { m ->
        listOf(m.name, m.formula, m.family, m.description, m.color).any { it.contains(search, true) } &&
            (family == "Toutes" || m.family == family) && m.hardness <= maxHardness &&
            (tab != 1 || favorites.contains(m.id))
    }
    MaterialTheme(colorScheme = lightColorScheme(primary = LeafGreen, secondary = Color(0xFF6D8F73), background = Color(0xFFF6F8F5), surface = Color.White, onSurface = LeafDeep)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text("LeafGeologie", fontWeight = FontWeight.Bold); Text("Explorer la Terre", style = MaterialTheme.typography.labelSmall) } },
                    actions = {
                        IconButton(onClick = {
                            val json = JSONObject().put("app","LeafGeologie").put("version","0.1.0").put("favorites",JSONArray(favorites.toList())).put("notes",notes).put("samples", JSONArray(samples.map { JSONObject().put("name",it.name).put("place",it.place).put("date",it.date).put("details",it.details) }))
                            val send = Intent(Intent.ACTION_SEND).setType("application/json").putExtra(Intent.EXTRA_TEXT,json.toString(2))
                            context.startActivity(Intent.createChooser(send,"Exporter mes données"))
                        }) { Icon(Icons.Default.IosShare, contentDescription = "Exporter JSON") }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(tab == 0, { tab = 0 }, icon = { Text("◈") }, label = { Text("Explorer") })
                    NavigationBarItem(tab == 1, { tab = 1 }, icon = { Icon(Icons.Default.BookmarkBorder, null) }, label = { Text("Favoris") })
                    NavigationBarItem(tab == 2, { tab = 2 }, icon = { Text("▤") }, label = { Text("Carnet") })
                    NavigationBarItem(tab == 3, { tab = 3 }, icon = { Text("✓") }, label = { Text("Quiz") })
                    NavigationBarItem(tab == 4, { tab = 4 }, icon = { Text("⚗") }, label = { Text("Labo") })
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            if (tab == 2) {
                Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Mon carnet géologique", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Un carnet de terrain hors ligne pour conserver tes trouvailles.")
                    Text("Notes libres", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = notes, onValueChange = { notes = it; prefs.edit().putString("notes", it).apply() }, modifier = Modifier.fillMaxWidth(), minLines = 3, label = { Text("Mes notes") }, placeholder = { Text("Questions, idées, observations générales…") })
                    HorizontalDivider()
                    Text("Ajouter un échantillon", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = sampleName, onValueChange = { sampleName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Nom ou identification provisoire") })
                    OutlinedTextField(value = samplePlace, onValueChange = { samplePlace = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Lieu de découverte (facultatif)") })
                    OutlinedTextField(value = sampleDetails, onValueChange = { sampleDetails = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, label = { Text("Description : couleur, texture, forme…") })
                    Button(onClick = {
                        if (sampleName.isNotBlank()) {
                            val entry = FieldSample(sampleName.trim(), samplePlace.trim(), java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.FRANCE).format(java.util.Date()), sampleDetails.trim())
                            samples = listOf(entry) + samples
                            val json = JSONArray()
                            samples.forEach { json.put(JSONObject().put("name",it.name).put("place",it.place).put("date",it.date).put("details",it.details)) }
                            prefs.edit().putString("samples",json.toString()).apply()
                            sampleName = ""; samplePlace = ""; sampleDetails = ""
                        }
                    }, enabled = sampleName.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Enregistrer l’échantillon") }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Mes échantillons", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${samples.size} enregistré(s)", color = LeafGreen, style = MaterialTheme.typography.labelMedium)
                    }
                    if (samples.isEmpty()) Text("Aucun échantillon pour le moment.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    samples.forEachIndexed { index, item ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = LeafMint)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = LeafDeep)
                                    IconButton(onClick = {
                                        samples = samples.filterIndexed { i, _ -> i != index }
                                        val json = JSONArray()
                                        samples.forEach { json.put(JSONObject().put("name",it.name).put("place",it.place).put("date",it.date).put("details",it.details)) }
                                        prefs.edit().putString("samples",json.toString()).apply()
                                    }) { Text("✕", color = LeafGreen) }
                                }
                                Text(item.date + if (item.place.isNotBlank()) " · ${item.place}" else "", style = MaterialTheme.typography.labelSmall, color = LeafGreen)
                                if (item.details.isNotBlank()) Text(item.details, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Text("Données conservées localement. Le lieu est facultatif : aucune géolocalisation automatique.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                }
            } else if (tab == 3) {
                QuizScreen(Modifier.fillMaxSize().padding(padding))
            } else if (tab == 4) {
                IdentificationLab(Modifier.fillMaxSize().padding(padding))
            } else if (tab == 5) {
                GeologyAtlas(Modifier.fillMaxSize().padding(padding)) { tab = 0 }
            } else if (tab == 6) {
                GeologyCompare(Modifier.fillMaxSize().padding(padding)) { tab = 0 }
            } else if (tab == 7) {
                WorldGeologyAtlas(Modifier.fillMaxSize().padding(padding)) { tab = 0 }
            } else {
                Column(Modifier.fillMaxSize().padding(padding)) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Surface(shape = RoundedCornerShape(20.dp), color = LeafDeep, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("ATLAS DES MINÉRAUX", color = Color(0xFFB7D9BD), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text("Comprendre les trésors de la Terre.", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Fiches et identification guidée · hors ligne", color = Color(0xFFD4E4D7), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Card(onClick = { tab = 5 }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = LeafMint)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("🌍", style = MaterialTheme.typography.headlineMedium)
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text("Atlas de l’histoire de la Terre", fontWeight = FontWeight.Bold)
                                    Text("Ères, fossiles, tectonique et volcans", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Ouvrir  ›", color = LeafGreen, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Card(onClick = { tab = 6 }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("⚖️", style = MaterialTheme.typography.headlineMedium)
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text("Comparer deux spécimens", fontWeight = FontWeight.Bold)
                                    Text("Propriétés côte à côte : composition, dureté, éclat…", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Ouvrir  ›", color = LeafGreen, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Card(onClick = { tab = 7 }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = LeafMint)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("🌐", style = MaterialTheme.typography.headlineMedium)
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text("Atlas géologique mondial", fontWeight = FontWeight.Bold)
                                    Text("Sites remarquables sur les six continents", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Explorer  ›", color = LeafGreen, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Minéral, formule, propriété…") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
                        Text("Famille minérale", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            families.forEach { f -> FilterChip(selected = family == f, onClick = { family = f }, label = { Text(f, maxLines = 1) }) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Dureté maximale : ${maxHardness.toInt()} Mohs", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                            TextButton(onClick = { maxHardness = 10f; family = "Toutes"; search = "" }) { Text("Réinitialiser") }
                        }
                        Slider(value = maxHardness, onValueChange = { maxHardness = it }, valueRange = 1f..10f, steps = 8)
                        Text("${visible.size} résultat(s)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(visible, key = { it.id }) { mineral ->
                            Card(onClick = { selected = mineral }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(14.dp), color = LeafMint, modifier = Modifier.size(48.dp)) {
                                        Box(contentAlignment = Alignment.Center) { Text("◆", color = LeafGreen, style = MaterialTheme.typography.titleLarge) }
                                    }
                                    Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(mineral.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        Text("${mineral.formula} · ${mineral.family}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(if (mineral.hardness > 0f) "Dureté ${mineral.hardness} Mohs · ${mineral.luster}" else "${mineral.luster} · fiche descriptive", style = MaterialTheme.typography.labelSmall, color = LeafGreen)
                                    }
                                    IconButton(onClick = {
                                        favorites = if (favorites.contains(mineral.id)) favorites - mineral.id else favorites + mineral.id
                                        prefs.edit().putStringSet("favorites",favorites).apply()
                                    }) { Icon(if (favorites.contains(mineral.id)) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, contentDescription = "Favori", tint = LeafGreen) }
                                }
                            }
                        }
                        if (visible.isEmpty()) item { Text("Aucun résultat. Modifie les filtres.", modifier = Modifier.padding(20.dp)) }
                    }
                }
            }
        }
        selected?.let { m ->
            AlertDialog(
                onDismissRequest = { selected = null },
                title = { Text(m.name, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(m.formula, color = LeafGreen, fontWeight = FontWeight.Bold)
                        Text(m.description)
                        HorizontalDivider()
                        DetailLine("Famille",m.family); DetailLine("Couleur",m.color)
                        DetailLine("Dureté", if (m.hardness > 0f) "${m.hardness} / 10 Mohs" else "Non applicable"); DetailLine("Éclat",m.luster)
                        DetailLine("Densité",m.density); DetailLine("Trace",m.streak); DetailLine("Clivage",m.cleavage)
                    }
                },
                confirmButton = { TextButton(onClick = { selected = null }) { Text("Fermer") } },
                dismissButton = { TextButton(onClick = { favorites = favorites + m.id; prefs.edit().putStringSet("favorites",favorites).apply() }) { Text("Ajouter aux favoris") } }
            )
        }
    }
}




private data class AtlasEntry(val period: String, val date: String, val life: String, val geology: String, val marker: String)

@Composable
private fun GeologyAtlas(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val eras = listOf(
        AtlasEntry("Précambrien", "4,54 milliards à 539 millions d’années", "Premières formes de vie, d’abord microbiennes ; oxygénation progressive de l’atmosphère.", "Formation des premiers continents et des très anciennes roches ; refroidissement de la Terre et mise en place des océans.", "🌋"),
        AtlasEntry("Cambrien", "539 à 485 millions d’années", "Grande diversification des animaux marins ; les organismes à parties dures se fossilisent plus facilement.", "Vastes mers peu profondes ; trilobites fréquents dans les archives fossiles.", "🦐"),
        AtlasEntry("Ordovicien et Silurien", "485 à 419 millions d’années", "Diversification marine ; premières plantes terrestres simples au cours de cette tranche.", "Sédimentation marine abondante, glaciation et variations du niveau marin.", "🌿"),
        AtlasEntry("Dévonien", "419 à 359 millions d’années", "Développement des poissons, premières forêts et premiers vertébrés tétrapodes.", "Récifs étendus et dépôts continentaux ; paysages terrestres en transformation.", "🐟"),
        AtlasEntry("Carbonifère et Permien", "359 à 252 millions d’années", "Forêts marécageuses à l’origine de nombreux charbons ; diversification des reptiles.", "Assemblage de la Pangée ; volcanisme et changements climatiques majeurs.", "🌳"),
        AtlasEntry("Trias", "252 à 201 millions d’années", "Reprise de la biodiversité après la crise de fin du Permien ; premiers dinosaures et mammifères.", "La Pangée commence à se fragmenter ; grands bassins sédimentaires.", "🦎"),
        AtlasEntry("Jurassique", "201 à 145 millions d’années", "Diversification des dinosaures ; premiers oiseaux connus.", "Ouverture progressive de domaines océaniques ; dépôts marins riches en ammonites.", "🦕"),
        AtlasEntry("Crétacé", "145 à 66 millions d’années", "Diversification des plantes à fleurs ; extinction majeure à la fin de la période.", "Niveau marin souvent élevé ; impact de Chicxulub à la limite Crétacé-Paléogène.", "🌼"),
        AtlasEntry("Paléogène et Néogène", "66 à 2,58 millions d’années", "Diversification des mammifères et oiseaux ; évolution des premiers hominines.", "Surrection de grandes chaînes de montagnes et évolution des climats et océans actuels.", "🐘"),
        AtlasEntry("Quaternaire", "2,58 millions d’années à aujourd’hui", "Évolution du genre Homo, apparition d’Homo sapiens et développement des sociétés humaines.", "Alternance de périodes glaciaires et interglaciaires ; modelage récent des paysages.", "🧊")
    )
    val topics = listOf(
        Triple("Divergence", "Deux plaques s’écartent : du magma peut remonter et former de la nouvelle croûte, notamment au niveau des dorsales océaniques.", "🌊"),
        Triple("Convergence", "Deux plaques se rapprochent : subduction possible si une plaque plonge sous l’autre, ou formation de montagnes lors d’une collision continentale.", "⛰️"),
        Triple("Coulissage", "Deux plaques glissent horizontalement l’une contre l’autre ; les contraintes peuvent provoquer des séismes.", "↔️"),
        Triple("Volcanisme", "Un volcan émet du magma devenu lave, des gaz et parfois des fragments solides. Le style éruptif dépend notamment du magma et du contexte.", "🌋")
    )
    Column(modifier.padding(horizontal = 16.dp, vertical = 14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("‹ Retour à l’exploration") }
        Text("Atlas géologique", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Une traversée chronologique de l’histoire de la Terre, puis les mécanismes qui façonnent sa surface.")
        Surface(color = LeafDeep, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("REPÈRES", color = Color(0xFFB7D9BD), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text("La Terre s’est formée il y a environ 4,54 milliards d’années. Les dates géologiques sont des repères arrondis.", color = Color.White)
            }
        }
        Text("Frise du temps géologique", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        eras.forEachIndexed { index, e ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (index % 2 == 0) LeafMint else Color.White)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
                    Text(e.marker, style = MaterialTheme.typography.headlineMedium)
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(e.period, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(e.date, style = MaterialTheme.typography.labelMedium, color = LeafGreen)
                        Text("Vie : ${e.life}", style = MaterialTheme.typography.bodySmall)
                        Text("Terre : ${e.geology}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Text("Tectonique des plaques", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        topics.forEach { (name, description, emoji) ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
                    Text(emoji, style = MaterialTheme.typography.headlineSmall)
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(name, fontWeight = FontWeight.Bold)
                        Text(description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Text("À retenir : fossiles, roches et structures géologiques sont des indices complémentaires pour reconstituer l’histoire d’une région.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun IdentificationLab(modifier: Modifier = Modifier) {
    var colorChoice by remember { mutableStateOf("Toutes") }
    var hardnessChoice by remember { mutableStateOf("Toutes") }
    var lusterChoice by remember { mutableStateOf("Tous") }
    var traceChoice by remember { mutableStateOf("Toutes") }
    val colorOptions = listOf("Toutes", "Blanc", "Noir", "Vert", "Rouge", "Jaune", "Violet", "Rose", "Gris")
    val hardnessOptions = listOf("Toutes", "Tendre (≤ 3)", "Moyenne (4–6)", "Dure (≥ 7)")
    val lusterOptions = listOf("Tous", "Vitreux", "Métallique", "Nacré", "Terreux", "Adamantin")
    val traceOptions = listOf("Toutes", "Blanche", "Noire", "Rouge", "Brune", "Grise")
    val candidates = minerals.filter { it.hardness > 0f }.filter { m ->
        (colorChoice == "Toutes" || m.color.contains(colorChoice, true)) &&
        (hardnessChoice == "Toutes" ||
            (hardnessChoice == "Tendre (≤ 3)" && m.hardness <= 3f) ||
            (hardnessChoice == "Moyenne (4–6)" && m.hardness in 4f..6f) ||
            (hardnessChoice == "Dure (≥ 7)" && m.hardness >= 7f)) &&
        (lusterChoice == "Tous" || m.luster.contains(lusterChoice, true)) &&
        (traceChoice == "Toutes" || m.streak.contains(traceChoice, true))
    }.take(8)
    Column(modifier.padding(horizontal = 16.dp, vertical = 14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Laboratoire d’identification", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Décris les propriétés observées sur ton échantillon. Le laboratoire filtre les fiches qui correspondent à tous tes critères.")
        Surface(color = LeafDeep, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("MÉTHODE", color = Color(0xFFB7D9BD), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text("Observe d’abord la couleur, puis estime la dureté et examine l’éclat et la trace.", color = Color.White)
            }
        }
        LabChoice("Couleur dominante", colorOptions, colorChoice) { colorChoice = it }
        LabChoice("Dureté Mohs", hardnessOptions, hardnessChoice) { hardnessChoice = it }
        LabChoice("Éclat", lusterOptions, lusterChoice) { lusterChoice = it }
        LabChoice("Couleur de la trace", traceOptions, traceChoice) { traceChoice = it }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Résultats correspondants", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = { colorChoice = "Toutes"; hardnessChoice = "Toutes"; lusterChoice = "Tous"; traceChoice = "Toutes" }) { Text("Effacer") }
        }
        if (candidates.isEmpty()) {
            Text("Aucune fiche ne correspond exactement à tous ces critères. Essaie d’élargir un filtre ou vérifie tes observations.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            candidates.forEach { m ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = LeafMint)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(m.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LeafDeep)
                        Text("${m.formula} · ${m.family}", style = MaterialTheme.typography.bodySmall)
                        Text("Dureté ${m.hardness} Mohs · ${m.color} · ${m.luster} · trace ${m.streak}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Text("Important : cette aide est indicative. Plusieurs minéraux peuvent partager des propriétés proches ; confirme avec plusieurs tests et une source fiable.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LabChoice(title: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { option ->
                FilterChip(selected = selected == option, onClick = { onSelect(option) }, label = { Text(option) })
            }
        }
    }
}

private data class QuizQuestion(val prompt: String, val choices: List<String>, val answer: Int, val explanation: String)

@Composable
private fun QuizScreen(modifier: Modifier = Modifier) {
    val questions = remember {
        listOf(
            QuizQuestion("Quel minéral sert de référence à 10 sur l'échelle de Mohs ?", listOf("Quartz", "Corindon", "Diamant", "Calcite"), 2, "Le diamant est le minéral de référence le plus dur de l'échelle de Mohs."),
            QuizQuestion("Quelle est la formule chimique du quartz ?", listOf("CaCO₃", "SiO₂", "NaCl", "Fe₂O₃"), 1, "Le quartz est composé de dioxyde de silicium : SiO₂."),
            QuizQuestion("Quelle roche volcanique est l'équivalent du granite ?", listOf("Rhyolite", "Gneiss", "Marbre", "Grès"), 0, "La rhyolite est une roche volcanique riche en silice, proche du granite par sa composition."),
            QuizQuestion("Quel minéral réagit à l'acide dilué ?", listOf("Halite", "Calcite", "Muscovite", "Diamant"), 1, "La calcite, constituant majeur des calcaires, réagit à l'acide dilué."),
            QuizQuestion("Quelle roche provient du métamorphisme d'un calcaire ?", listOf("Basalte", "Ardoise", "Marbre", "Obsidienne"), 2, "Le marbre se forme par recristallisation d'un calcaire ou d'une dolomie."),
            QuizQuestion("Quel fossile possède une coquille enroulée ?", listOf("Trilobite", "Ammonite", "Bélemnite", "Nummulite"), 1, "Les ammonites sont des céphalopodes marins à coquille généralement enroulée."),
            QuizQuestion("Quelle est la dureté du talc sur l'échelle de Mohs ?", listOf("1", "3", "5", "7"), 0, "Le talc est le minéral le plus tendre de l'échelle de Mohs."),
            QuizQuestion("Quelle roche est un verre volcanique naturel ?", listOf("Conglomérat", "Obsidienne", "Quartzite", "Gneiss"), 1, "L'obsidienne se forme lors du refroidissement rapide d'une lave, sans cristallisation notable.")
        )
    }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var answer by remember { mutableIntStateOf(-1) }
    val q = questions[index]
    Column(modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Quiz géologique", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Teste tes connaissances et découvre pourquoi une réponse est correcte.")
        LinearProgressIndicator(progress = { (index + 1).toFloat() / questions.size }, modifier = Modifier.fillMaxWidth(), color = LeafGreen)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Question ${index + 1} / ${questions.size}", style = MaterialTheme.typography.labelLarge)
            Text("Score : $score", style = MaterialTheme.typography.labelLarge, color = LeafGreen, fontWeight = FontWeight.Bold)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(q.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                q.choices.forEachIndexed { i, choice ->
                    OutlinedButton(
                        onClick = { if (answer == -1) { answer = i; if (i == q.answer) score++ } },
                        enabled = answer == -1,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (answer == i) LeafMint else Color.Transparent,
                            contentColor = LeafDeep
                        )
                    ) { Text(choice) }
                }
                if (answer != -1) {
                    Text(if (answer == q.answer) "Bonne réponse !" else "Pas tout à fait : la bonne réponse est ${q.choices[q.answer]}.", color = LeafGreen, fontWeight = FontWeight.Bold)
                    Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (index == questions.lastIndex && answer != -1) {
            Text("Quiz terminé : $score / ${questions.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { index = 0; score = 0; answer = -1 }, modifier = Modifier.fillMaxWidth()) { Text("Recommencer") }
        } else {
            Button(onClick = { if (answer != -1) { index++; answer = -1 } }, enabled = answer != -1, modifier = Modifier.fillMaxWidth()) { Text("Question suivante") }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Text(value, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodySmall)
    }
}


@Composable
private fun GeologyCompare(modifier: Modifier = Modifier, onBack: () -> Unit) {
    var first by remember { mutableStateOf(minerals.first()) }
    var second by remember { mutableStateOf(minerals.getOrElse(1) { minerals.first() }) }
    var firstOpen by remember { mutableStateOf(false) }
    var secondOpen by remember { mutableStateOf(false) }
    Column(modifier.padding(horizontal = 16.dp, vertical = 14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("‹ Retour à l’exploration") }
        Text("Comparateur géologique", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Choisis deux fiches du catalogue pour comparer leurs caractéristiques. Les valeurs non applicables aux roches et fossiles sont indiquées comme telles.")
        Text("Premier spécimen", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { firstOpen = true }, modifier = Modifier.fillMaxWidth()) { Text(first.name + "  ▾") }
            DropdownMenu(expanded = firstOpen, onDismissRequest = { firstOpen = false }, modifier = Modifier.heightIn(max = 320.dp)) {
                minerals.forEach { item ->
                    DropdownMenuItem(text = { Text(item.name) }, onClick = { first = item; firstOpen = false })
                }
            }
        }
        Text("Second spécimen", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { secondOpen = true }, modifier = Modifier.fillMaxWidth()) { Text(second.name + "  ▾") }
            DropdownMenu(expanded = secondOpen, onDismissRequest = { secondOpen = false }, modifier = Modifier.heightIn(max = 320.dp)) {
                minerals.forEach { item ->
                    DropdownMenuItem(text = { Text(item.name) }, onClick = { second = item; secondOpen = false })
                }
            }
        }
        Surface(color = LeafDeep, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(first.name, modifier = Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold)
                Text(second.name, modifier = Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        CompareLine("Formule / composition", first.formula, second.formula)
        CompareLine("Famille", first.family, second.family)
        CompareLine("Couleur", first.color, second.color)
        CompareLine("Dureté Mohs", if (first.hardness > 0f) "${first.hardness} / 10" else "Non applicable", if (second.hardness > 0f) "${second.hardness} / 10" else "Non applicable")
        CompareLine("Éclat / texture", first.luster, second.luster)
        CompareLine("Densité", first.density, second.density)
        CompareLine("Trace", first.streak, second.streak)
        CompareLine("Clivage", first.cleavage, second.cleavage)
        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = LeafMint)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("À propos du premier", fontWeight = FontWeight.Bold, color = LeafDeep)
                Text(first.description, style = MaterialTheme.typography.bodySmall)
                HorizontalDivider()
                Text("À propos du second", fontWeight = FontWeight.Bold, color = LeafDeep)
                Text(second.description, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("Conseil : la dureté Mohs concerne les minéraux. Elle n’est pas utilisée ici pour les roches et les fossiles.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CompareLine(label: String, left: String, right: String) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = LeafGreen, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(left, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Text(right, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}


private data class WorldGeologySite(
    val continent: String, val name: String, val country: String,
    val type: String, val formation: String, val observe: String, val marker: String
)

private val worldGeologySites = listOf(
    WorldGeologySite("Europe","Chaussée des Géants","Irlande du Nord, Royaume-Uni","Coulées basaltiques","Des laves basaltiques se sont refroidies et fracturées en colonnes polygonales il y a environ 60 millions d’années.","Colonnes de basalte, falaises et succession de coulées volcaniques.","🇬🇧"),
    WorldGeologySite("Europe","Dolomites","Italie","Montagnes et anciennes plateformes carbonatées","Des récifs et dépôts marins anciens ont été soulevés et modelés par la tectonique, l’érosion et les glaciations.","Tours calcaires, couches sédimentaires et traces d’anciens environnements marins.","🇮🇹"),
    WorldGeologySite("Europe","Santorin","Grèce","Caldeira volcanique","L’édifice volcanique a connu plusieurs phases éruptives et l’effondrement d’une partie du volcan a contribué à former la caldeira.","Falaises de dépôts volcaniques, ponces et paysages de caldeira.","🇬🇷"),
    WorldGeologySite("Asie","Himalaya","Népal, Inde, Bhoutan, Chine et Pakistan","Chaîne de collision continentale","La convergence de la plaque indienne et de la plaque eurasienne provoque le raccourcissement et le soulèvement de la croûte.","Plis, failles, roches métamorphiques et hauts reliefs.","🏔️"),
    WorldGeologySite("Asie","Mont Fuji","Japon","Volcan composite","Le Fuji est un stratovolcan construit par l’accumulation de produits éruptifs au fil de plusieurs phases volcaniques.","Cône volcanique, coulées de lave et dépôts pyroclastiques.","🇯🇵"),
    WorldGeologySite("Asie","Karst de Guilin","Chine","Relief karstique","La dissolution progressive de roches carbonatées par l’eau a sculpté des reliefs isolés et des vallées.","Pics calcaires, grottes, dolines et rivières.","🇨🇳"),
    WorldGeologySite("Afrique","Vallée du Rift est-africain","Éthiopie, Kenya, Tanzanie et pays voisins","Rift continental","L’extension de la lithosphère étire et fracture la croûte, avec une activité volcanique et sismique associée.","Escarpements, fossés tectoniques, lacs et volcans.","🌍"),
    WorldGeologySite("Afrique","Cratère du Ngorongoro","Tanzanie","Grande caldeira volcanique","L’effondrement d’un ancien édifice volcanique a laissé une vaste dépression circulaire.","Bord de caldeira, roches volcaniques et dépôts liés à l’activité passée.","🇹🇿"),
    WorldGeologySite("Amérique du Nord","Grand Canyon","États-Unis","Canyon et strates sédimentaires","Le Colorado a incisé un plateau soulevé, exposant une succession de couches rocheuses représentant une longue histoire géologique.","Strates horizontales, discordances et roches très anciennes dans les profondeurs du canyon.","🇺🇸"),
    WorldGeologySite("Amérique du Nord","Yellowstone","États-Unis","Caldeira et système hydrothermal","Un vaste champ volcanique rhyolitique a connu plusieurs cycles éruptifs et conserve une activité hydrothermale importante.","Sources chaudes, geysers, dépôts de tuf et reliefs volcaniques.","🇺🇸"),
    WorldGeologySite("Amérique du Sud","Îles Galápagos","Équateur","Archipel volcanique océanique","Les îles se sont formées par volcanisme au-dessus d’une zone de remontée mantellique ; les îles occidentales sont généralement plus jeunes.","Cônes volcaniques, coulées de lave et évolution des îles d’ouest en est.","🇪🇨"),
    WorldGeologySite("Amérique du Sud","Salar d’Atacama","Chili","Bassin évaporitique","Dans un bassin aride fermé, l’évaporation concentre les sels et favorise la formation de dépôts évaporitiques.","Croûtes salines, saumures et dépôts de sels.","🇨🇱"),
    WorldGeologySite("Océanie","Uluru","Australie","Grand relief de grès","Ce relief est constitué de grès et de roches sédimentaires fortement inclinées, exposés par l’érosion du paysage environnant.","Stratification, fractures et formes sculptées par l’altération.","🇦🇺"),
    WorldGeologySite("Océanie","Tongariro","Nouvelle-Zélande","Complexe volcanique","Un ensemble de volcans construit par des épisodes successifs de volcanisme dans une zone de subduction.","Cônes, cratères, coulées et dépôts volcaniques.","🇳🇿"),
    WorldGeologySite("Océanie","Grande Barrière de corail","Australie","Structure récifale biogénique","Des organismes constructeurs de récifs ont édifié une vaste structure carbonatée au fil du temps, sur un socle géologique plus ancien.","Récifs, sédiments carbonatés et relations entre organismes et géologie.","🐠"),
    WorldGeologySite("Antarctique","Vallées sèches de McMurdo","Antarctique","Paysage glaciaire et désert froid","Le climat extrêmement sec et les vents catabatiques limitent la couverture de glace dans certaines vallées, où l’on observe des formes glaciaires et périglaciaires.","Moraines, glaciers, sols polygonaux et roches exposées.","🧊")
)

@Composable
private fun WorldGeologyAtlas(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val continents = listOf("Tous","Europe","Asie","Afrique","Amérique du Nord","Amérique du Sud","Océanie","Antarctique")
    var selectedContinent by remember { mutableStateOf("Tous") }
    val sites = worldGeologySites.filter { selectedContinent == "Tous" || it.continent == selectedContinent }
    Column(modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        TextButton(onClick = onBack) { Text("‹ Retour à l’exploration") }
        Text("Atlas géologique mondial", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Des exemples de paysages et de formations géologiques répartis sur les six continents habités et l’Antarctique.")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            continents.forEach { continent ->
                FilterChip(selected = selectedContinent == continent, onClick = { selectedContinent = continent }, label = { Text(continent) })
            }
        }
        Text("${sites.size} site(s) présenté(s)", style = MaterialTheme.typography.labelMedium, color = LeafGreen)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(sites, key = { it.name }) { site ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (site.continent == "Europe") LeafMint else Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(site.marker, style = MaterialTheme.typography.headlineSmall)
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(site.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${site.country} · ${site.continent}", style = MaterialTheme.typography.labelSmall, color = LeafGreen)
                            }
                        }
                        Text(site.type, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(site.formation, style = MaterialTheme.typography.bodySmall)
                        Text("À observer : ${site.observe}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
