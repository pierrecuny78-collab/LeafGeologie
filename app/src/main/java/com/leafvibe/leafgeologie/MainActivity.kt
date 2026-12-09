package com.leafvibe.leafgeologie

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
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
    Mineral("fern_fossil","Fougère fossile","Empreinte végétale","Fossiles","Noir sur roche claire",0f,"Fossile","—","—","—","Empreinte de fronde végétale conservée dans une roche sédimentaire.")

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
                            val json = JSONObject().put("app","LeafGeologie").put("version","0.1.0").put("favorites",JSONArray(favorites.toList())).put("notes",notes)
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
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            if (tab == 2) {
                Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Mon carnet géologique", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Conserve tes observations et recherches sur le terrain.")
                    OutlinedTextField(value = notes, onValueChange = { notes = it; prefs.edit().putString("notes",it).apply() }, modifier = Modifier.fillMaxWidth().weight(1f), label = { Text("Mes observations") }, placeholder = { Text("Roche observée, lieu, couleur, texture…") })
                    Text("Enregistrement automatique sur cet appareil", color = LeafGreen, style = MaterialTheme.typography.labelSmall)
                }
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

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Text(value, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodySmall)
    }
}
