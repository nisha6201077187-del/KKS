package com.example.model

import androidx.compose.ui.graphics.Color

enum class IndianRegion(val label: String) {
    ALL("All India"),
    NORTH("North"),
    HIMALAYA("Himalaya"),
    WEST("West"),
    CENTRAL("Central"),
    EAST("East"),
    SOUTH("South"),
    NORTHEAST("Northeast"),
    UT("UTs & Islands")
}

enum class LandmarkStyle {
    SNOW_PEAKS, FORT_DOME, PALM_COAST, CITY_SKYLINE, BRIDGE_ARCH, TEMPLE_TOWER, TEA_HILLS, DESERT_DUNES, FOREST_FALLS
}

enum class TreeStyle {
    PINE, PALM, BANYAN, CACTUS, CYPRESS, BAMBOO
}

enum class VehicleKind {
    BUS, CAR, TRACTOR
}

data class VehicleSpec(
    val id: String,
    val name: String,
    val kind: VehicleKind,
    val subtitle: String,
    val priceCoins: Long,
    val topSpeedKmh: Float,
    val accelRate: Float,
    val brakeRate: Float,
    val handling: Float,
    val capacity: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val sideLabel: String
)

data class AccessorySpec(
    val id: String,
    val label: String,
    val subtitle: String
)

data class StateRouteSpec(
    val code: String,
    val stateName: String,
    val routeTitle: String,
    val region: IndianRegion,
    val distanceMeters: Float,
    val stops: List<String>,
    val defaultWeather: WeatherMode,
    val allowSnow: Boolean,
    val landmark: LandmarkStyle,
    val treeStyle: TreeStyle,
    val hillColor: Color,
    val farHillColor: Color,
    val grassLight: Color,
    val grassDark: Color,
    val roadTint: Color,
    val curveIntensity: Float,
    val elevationIntensity: Float,
    val baseFarePerPassenger: Int
)

object GameCatalog {

    val lightAccessories: List<AccessorySpec> = listOf(
        AccessorySpec("headlights", "Twin LED Headlights", "High-power highway beam"),
        AccessorySpec("fog_lamps", "Yellow Fog Lamps", "Monsoon & ghat visibility"),
        AccessorySpec("roof_bar", "Roof Marker LED Bar", "Amber & white crown strip"),
        AccessorySpec("side_garland", "Side Fairy Lights", "Colorful running bulbs"),
        AccessorySpec("underglow", "Neon Underglow", "Peacock teal chassis glow"),
        AccessorySpec("destination_led", "LED Destination Board", "Glowing state route sign"),
        AccessorySpec("hazard_blinkers", "Hazard Blinkers", "Twin amber safety flashers"),
        AccessorySpec("cabin_glow", "Cabin Interior Glow", "Warm passenger bay lights")
    )

    val decorAccessories: List<AccessorySpec> = listOf(
        AccessorySpec("marigold", "Marigold Garland", "Fresh orange toran across front"),
        AccessorySpec("karan_livery", "Karan Singh Livery", "Bold side-panel lettering"),
        AccessorySpec("brass_crest", "Brass Crown Crest", "Royal highway emblem"),
        AccessorySpec("peacock_trim", "Peacock Bumper Art", "Vibrant teal-gold stripes"),
        AccessorySpec("roof_rack", "Roof Luggage Carrier", "Classic intercity suitcases"),
        AccessorySpec("festival_ribbons", "Festival Ribbons", "Fluttering roof tassels")
    )

    val vehicles: List<VehicleSpec> = listOf(
        VehicleSpec(
            id = "bus_surya",
            name = "Surya Deluxe 2+2",
            kind = VehicleKind.BUS,
            subtitle = "Express interstate coach",
            priceCoins = 0L,
            topSpeedKmh = 132f,
            accelRate = 21f,
            brakeRate = 38f,
            handling = 1.05f,
            capacity = 44,
            primaryColor = Color(0xFFD93829),
            secondaryColor = Color(0xFFFFA726),
            accentColor = Color(0xFFF2B705),
            sideLabel = "KARAN SINGH"
        ),
        VehicleSpec(
            id = "bus_rajputana",
            name = "Rajputana Sleeper",
            kind = VehicleKind.BUS,
            subtitle = "Royal saffron-blue Volvo coach",
            priceCoins = 2200L,
            topSpeedKmh = 148f,
            accelRate = 25f,
            brakeRate = 42f,
            handling = 1.12f,
            capacity = 52,
            primaryColor = Color(0xFFFF7A18),
            secondaryColor = Color(0xFF154360),
            accentColor = Color(0xFFF8D24C),
            sideLabel = "KARAN SINGH"
        ),
        VehicleSpec(
            id = "bus_himalaya",
            name = "Himalaya Ghat Mini",
            kind = VehicleKind.BUS,
            subtitle = "Agile hill-climb mountain bus",
            priceCoins = 1600L,
            topSpeedKmh = 122f,
            accelRate = 27f,
            brakeRate = 45f,
            handling = 1.28f,
            capacity = 30,
            primaryColor = Color(0xFF138D75),
            secondaryColor = Color(0xFFF5F2E9),
            accentColor = Color(0xFFFF9933),
            sideLabel = "KARAN SINGH"
        ),
        VehicleSpec(
            id = "bus_dakshin",
            name = "Dakshin Luxury AC",
            kind = VehicleKind.BUS,
            subtitle = "Multi-axle flagship sleeper",
            priceCoins = 3800L,
            topSpeedKmh = 158f,
            accelRate = 28f,
            brakeRate = 46f,
            handling = 1.16f,
            capacity = 58,
            primaryColor = Color(0xFF0E7C7B),
            secondaryColor = Color(0xFF102533),
            accentColor = Color(0xFF42F5E0),
            sideLabel = "KARAN SINGH"
        ),
        VehicleSpec(
            id = "bus_volvo_karan",
            name = "Karan Volvo B11R",
            kind = VehicleKind.BUS,
            subtitle = "HD multi-axle highway king AC sleeper",
            priceCoins = 5200L,
            topSpeedKmh = 166f,
            accelRate = 31f,
            brakeRate = 50f,
            handling = 1.24f,
            capacity = 62,
            primaryColor = Color(0xFF1B3A5C),
            secondaryColor = Color(0xFF0C1724),
            accentColor = Color(0xFFFFB703),
            sideLabel = "KARAN SINGH"
        ),
        VehicleSpec(
            id = "bus_state_express",
            name = "Bharat State Express",
            kind = VehicleKind.BUS,
            subtitle = "Classic red-gold interstate deluxe",
            priceCoins = 900L,
            topSpeedKmh = 128f,
            accelRate = 23f,
            brakeRate = 40f,
            handling = 1.08f,
            capacity = 48,
            primaryColor = Color(0xFFB71C1C),
            secondaryColor = Color(0xFFF5F2E9),
            accentColor = Color(0xFFFFC107),
            sideLabel = "KARAN SINGH"
        ),
        VehicleSpec(
            id = "car_karan",
            name = "Karan Cruiser SUV",
            kind = VehicleKind.CAR,
            subtitle = "Fast touring SUV with side branding",
            priceCoins = 0L,
            topSpeedKmh = 168f,
            accelRate = 34f,
            brakeRate = 50f,
            handling = 1.35f,
            capacity = 7,
            primaryColor = Color(0xFF1F4E78),
            secondaryColor = Color(0xFFEDF2F7),
            accentColor = Color(0xFFFF9933),
            sideLabel = "KARAN"
        ),
        VehicleSpec(
            id = "car_karan_safari",
            name = "Karan Safari 4x4",
            kind = VehicleKind.CAR,
            subtitle = "Turbo overland SUV for ghats & snow",
            priceCoins = 1800L,
            topSpeedKmh = 182f,
            accelRate = 38f,
            brakeRate = 54f,
            handling = 1.42f,
            capacity = 7,
            primaryColor = Color(0xFFD84315),
            secondaryColor = Color(0xFF212121),
            accentColor = Color(0xFFFFE082),
            sideLabel = "KARAN"
        ),
        VehicleSpec(
            id = "tractor_kisan",
            name = "Kisan Shakti Tractor",
            kind = VehicleKind.TRACTOR,
            subtitle = "Heavy farm tractor with loaded trolley",
            priceCoins = 0L,
            topSpeedKmh = 74f,
            accelRate = 18f,
            brakeRate = 34f,
            handling = 0.92f,
            capacity = 14,
            primaryColor = Color(0xFF2E7D32),
            secondaryColor = Color(0xFFD32F2F),
            accentColor = Color(0xFFF2B705),
            sideLabel = "KARAN"
        ),
        VehicleSpec(
            id = "tractor_punjab",
            name = "Punjab Sher 4WD",
            kind = VehicleKind.TRACTOR,
            subtitle = "High-torque highway hauler with DJ trolley",
            priceCoins = 1400L,
            topSpeedKmh = 92f,
            accelRate = 24f,
            brakeRate = 38f,
            handling = 1.02f,
            capacity = 18,
            primaryColor = Color(0xFF1565C0),
            secondaryColor = Color(0xFFE65100),
            accentColor = Color(0xFFFFD54F),
            sideLabel = "KARAN"
        )
    )

    fun vehicleById(id: String): VehicleSpec =
        vehicles.firstOrNull { it.id == id } ?: vehicles.first()

    val routes: List<StateRouteSpec> = listOf(
        // HIMALAYA
        StateRouteSpec("HP", "Himachal Pradesh", "Manali → Rohtang Pass", IndianRegion.HIMALAYA, 4200f,
            listOf("Manali Mall Rd", "Kothi Stop", "Gulaba View", "Marhi Dhaba", "Rohtang Pass"),
            WeatherMode.SNOW, true, LandmarkStyle.SNOW_PEAKS, TreeStyle.PINE,
            Color(0xFF3A5A63), Color(0xFF6B8A99), Color(0xFF5D7A62), Color(0xFF4A6650), Color(0xFF2E353E), 1.3f, 1.4f, 65),
        StateRouteSpec("UK", "Uttarakhand", "Dehradun → Mussoorie", IndianRegion.HIMALAYA, 3800f,
            listOf("Dehradun ISBT", "Rajpur Rd", "Kuthal Gate", "Bhatta Falls", "Library Chowk"),
            WeatherMode.FOG, true, LandmarkStyle.SNOW_PEAKS, TreeStyle.PINE,
            Color(0xFF2E5947), Color(0xFF5E838F), Color(0xFF3E6F4E), Color(0xFF30593E), Color(0xFF30363C), 1.25f, 1.35f, 60),
        StateRouteSpec("LA", "Ladakh", "Leh → Khardung La", IndianRegion.UT, 4400f,
            listOf("Leh Main Market", "Shanti Stupa Rd", "South Pullu", "Snow Point", "Khardung La"),
            WeatherMode.SNOW, true, LandmarkStyle.SNOW_PEAKS, TreeStyle.PINE,
            Color(0xFF7B6956), Color(0xFF9EAAB5), Color(0xFF9C8B74), Color(0xFF8A7963), Color(0xFF383B40), 1.2f, 1.45f, 75),
        StateRouteSpec("JK", "Jammu & Kashmir", "Srinagar → Gulmarg", IndianRegion.UT, 4000f,
            listOf("Lal Chowk", "Tangmarg Stand", "Chinar Crossing", "Pine Gate", "Gulmarg Gondola"),
            WeatherMode.SNOW, true, LandmarkStyle.SNOW_PEAKS, TreeStyle.PINE,
            Color(0xFF355C54), Color(0xFF7D9CAE), Color(0xFF4A7856), Color(0xFF3B6345), Color(0xFF2F343D), 1.1f, 1.2f, 70),

        // NORTH
        StateRouteSpec("PB", "Punjab", "Amritsar → Wagah Highway", IndianRegion.NORTH, 3600f,
            listOf("Amritsar Bus Stand", "Golden Temple Gate", "Chheharta", "Attari Dhaba", "Wagah Plaza"),
            WeatherMode.CLEAR, false, LandmarkStyle.FORT_DOME, TreeStyle.BANYAN,
            Color(0xFF8A8E42), Color(0xFFB8B362), Color(0xFF85A838), Color(0xFF6F902C), Color(0xFF34373B), 0.7f, 0.5f, 50),
        StateRouteSpec("HR", "Haryana", "Gurugram → Kurukshetra", IndianRegion.NORTH, 3800f,
            listOf("Gurugram ISBT", "Sonipat Bypass", "Panipat Toll", "Karnal Haveli", "Kurukshetra"),
            WeatherMode.CLEAR, false, LandmarkStyle.CITY_SKYLINE, TreeStyle.BANYAN,
            Color(0xFF6D7A4C), Color(0xFF98A377), Color(0xFF759642), Color(0xFF5E7C33), Color(0xFF32363B), 0.65f, 0.45f, 48),
        StateRouteSpec("DL", "Delhi NCT", "ISBT Kashmere Gate → India Gate", IndianRegion.UT, 3200f,
            listOf("Kashmere Gate", "Red Fort Stop", "Connaught Place", "Mandi House", "India Gate"),
            WeatherMode.AUTO, false, LandmarkStyle.FORT_DOME, TreeStyle.BANYAN,
            Color(0xFF4E5B66), Color(0xFF72818E), Color(0xFF5B7D4A), Color(0xFF4B693C), Color(0xFF2D3137), 0.75f, 0.35f, 45),
        StateRouteSpec("CH", "Chandigarh", "Sector 17 → Sukhna Lake", IndianRegion.UT, 3000f,
            listOf("ISBT Sector 17", "Rose Garden", "Rock Garden", "High Court", "Sukhna Lake"),
            WeatherMode.CLEAR, false, LandmarkStyle.CITY_SKYLINE, TreeStyle.CYPRESS,
            Color(0xFF4A6B5C), Color(0xFF79998A), Color(0xFF4B8C4F), Color(0xFF3B733E), Color(0xFF31353A), 0.6f, 0.35f, 45),
        StateRouteSpec("UP", "Uttar Pradesh", "Agra → Varanasi Express", IndianRegion.NORTH, 4600f,
            listOf("Agra Idgah", "Taj East Gate", "Kanpur Bridge", "Prayagraj Sangam", "Varanasi Cantt"),
            WeatherMode.CLEAR, false, LandmarkStyle.FORT_DOME, TreeStyle.BANYAN,
            Color(0xFF7E7555), Color(0xFFB3A682), Color(0xFF7D9248), Color(0xFF697B3A), Color(0xFF35373B), 0.75f, 0.5f, 55),

        // WEST
        StateRouteSpec("RJ", "Rajasthan", "Jaipur → Amber Fort", IndianRegion.WEST, 3900f,
            listOf("Sindhi Camp", "Hawa Mahal", "Jal Mahal", "Kanak Valley", "Amber Fort"),
            WeatherMode.CLEAR, false, LandmarkStyle.DESERT_DUNES, TreeStyle.CACTUS,
            Color(0xFFB97B48), Color(0xFFD9A773), Color(0xFFC99D5E), Color(0xFFB3884D), Color(0xFF3B3531), 0.9f, 0.8f, 58),
        StateRouteSpec("GJ", "Gujarat", "Ahmedabad → Gir Forest", IndianRegion.WEST, 4100f,
            listOf("Geeta Mandir", "SG Highway", "Rajkot Stand", "Junagadh Gate", "Sasan Gir"),
            WeatherMode.CLEAR, false, LandmarkStyle.DESERT_DUNES, TreeStyle.CACTUS,
            Color(0xFF9C7B4B), Color(0xFFC7A876), Color(0xFF9EA04E), Color(0xFF87893E), Color(0xFF343537), 0.8f, 0.55f, 52),
        StateRouteSpec("MH", "Maharashtra", "Mumbai → Lonavala Ghat", IndianRegion.WEST, 4200f,
            listOf("Dadar TT", "Vashi Bridge", "Khandala Point", "Tiger Leap", "Lonavala"),
            WeatherMode.RAIN, false, LandmarkStyle.CITY_SKYLINE, TreeStyle.PALM,
            Color(0xFF2D534B), Color(0xFF4F7B78), Color(0xFF3C7346), Color(0xFF2E5E38), Color(0xFF2A3038), 1.25f, 1.2f, 62),
        StateRouteSpec("GA", "Goa", "Panaji → Baga Coastal Rd", IndianRegion.WEST, 3300f,
            listOf("Panaji KTC", "Miramar Beach", "Mandovi Bridge", "Calangute", "Baga Circle"),
            WeatherMode.RAIN, false, LandmarkStyle.PALM_COAST, TreeStyle.PALM,
            Color(0xFF2B6E68), Color(0xFF5CA2A6), Color(0xFF499352), Color(0xFF397A42), Color(0xFF30353C), 0.95f, 0.5f, 56),
        StateRouteSpec("DN", "Dadra & Daman", "Daman Jetty → Silvassa", IndianRegion.UT, 3100f,
            listOf("Nani Daman", "Moti Daman Fort", "Vapi Crossing", "Naroli Rd", "Silvassa Hub"),
            WeatherMode.CLEAR, false, LandmarkStyle.PALM_COAST, TreeStyle.PALM,
            Color(0xFF386F66), Color(0xFF6CA199), Color(0xFF528D4E), Color(0xFF41753D), Color(0xFF32363A), 0.8f, 0.45f, 48),

        // CENTRAL
        StateRouteSpec("MP", "Madhya Pradesh", "Bhopal → Khajuraho", IndianRegion.CENTRAL, 4000f,
            listOf("Habibganj ISBT", "Upper Lake", "Sanchi Stupa", "Sagar Bypass", "Khajuraho"),
            WeatherMode.CLEAR, false, LandmarkStyle.TEMPLE_TOWER, TreeStyle.BANYAN,
            Color(0xFF5F6E47), Color(0xFF8E9B74), Color(0xFF638A42), Color(0xFF507234), Color(0xFF34363A), 0.9f, 0.7f, 54),
        StateRouteSpec("CG", "Chhattisgarh", "Raipur → Chitrakote Falls", IndianRegion.CENTRAL, 3900f,
            listOf("Raipur Pandri", "Dhamtari Gate", "Kanker Forest", "Jagdalpur", "Chitrakote"),
            WeatherMode.RAIN, false, LandmarkStyle.FOREST_FALLS, TreeStyle.BAMBOO,
            Color(0xFF2F5E48), Color(0xFF5B8772), Color(0xFF3D7B47), Color(0xFF306338), Color(0xFF2F3439), 1.0f, 0.85f, 55),

        // EAST
        StateRouteSpec("WB", "West Bengal", "Kolkata → Darjeeling", IndianRegion.EAST, 4500f,
            listOf("Esplanade", "Howrah Bridge", "Siliguri Jn", "Kurseong Hill", "Darjeeling Mall"),
            WeatherMode.FOG, true, LandmarkStyle.BRIDGE_ARCH, TreeStyle.PINE,
            Color(0xFF2D594B), Color(0xFF648D88), Color(0xFF3E8248), Color(0xFF316B3A), Color(0xFF2F353C), 1.2f, 1.1f, 62),
        StateRouteSpec("BR", "Bihar", "Patna → Bodh Gaya", IndianRegion.EAST, 3700f,
            listOf("Patna Mithapur", "Gandhi Setu", "Jehanabad", "Gaya Junction", "Bodh Gaya"),
            WeatherMode.CLEAR, false, LandmarkStyle.TEMPLE_TOWER, TreeStyle.BANYAN,
            Color(0xFF6A7349), Color(0xFF97A173), Color(0xFF6D9144), Color(0xFF5A7936), Color(0xFF34363B), 0.75f, 0.45f, 50),
        StateRouteSpec("JH", "Jharkhand", "Ranchi → Netarhat Hills", IndianRegion.EAST, 3800f,
            listOf("Khadgarha Stand", "Hundru Rd", "Gumla Valley", "Lohardaga", "Netarhat"),
            WeatherMode.FOG, false, LandmarkStyle.FOREST_FALLS, TreeStyle.BANYAN,
            Color(0xFF335943), Color(0xFF638A74), Color(0xFF437A48), Color(0xFF35643A), Color(0xFF30353B), 1.1f, 1.0f, 54),
        StateRouteSpec("OD", "Odisha", "Bhubaneswar → Puri Konark", IndianRegion.EAST, 3700f,
            listOf("Baramunda ISBT", "Lingaraj Gate", "Pipili Applique", "Konark Wheel", "Puri Beach"),
            WeatherMode.RAIN, false, LandmarkStyle.TEMPLE_TOWER, TreeStyle.PALM,
            Color(0xFF3B6B62), Color(0xFF6DA099), Color(0xFF4B8E4C), Color(0xFF3B743C), Color(0xFF30353A), 0.85f, 0.55f, 55),

        // SOUTH
        StateRouteSpec("KL", "Kerala", "Kochi → Munnar Hills", IndianRegion.SOUTH, 4200f,
            listOf("Vyttila Hub", "Aluva Bridge", "Adimali Ghat", "Cheeyappara", "Munnar Tea Town"),
            WeatherMode.RAIN, false, LandmarkStyle.TEA_HILLS, TreeStyle.PALM,
            Color(0xFF1E5B49), Color(0xFF4F8E7F), Color(0xFF2D854A), Color(0xFF216939), Color(0xFF2C343A), 1.3f, 1.25f, 64),
        StateRouteSpec("TN", "Tamil Nadu", "Chennai → Ooty Nilgiris", IndianRegion.SOUTH, 4300f,
            listOf("Koyambedu CMBT", "Mahabalipuram", "Coimbatore", "Coonoor Ghat", "Ooty Lake"),
            WeatherMode.AUTO, false, LandmarkStyle.TEMPLE_TOWER, TreeStyle.PALM,
            Color(0xFF2E5C50), Color(0xFF659288), Color(0xFF3D8247), Color(0xFF2E6837), Color(0xFF2E343B), 1.15f, 1.05f, 60),
        StateRouteSpec("KA", "Karnataka", "Bengaluru → Coorg Mysuru", IndianRegion.SOUTH, 4100f,
            listOf("Majestic KBS", "Ramanagara", "Mysuru Palace", "Kushalnagar", "Madikeri"),
            WeatherMode.RAIN, false, LandmarkStyle.FORT_DOME, TreeStyle.PALM,
            Color(0xFF2B5948), Color(0xFF5D8A7B), Color(0xFF3C804A), Color(0xFF2E673A), Color(0xFF2D333B), 1.05f, 0.95f, 58),
        StateRouteSpec("TS", "Telangana", "Hyderabad → Warangal", IndianRegion.SOUTH, 3700f,
            listOf("MGBS Hyderabad", "Charminar Rd", "Uppal Ring", "Bhongir Fort", "Warangal"),
            WeatherMode.CLEAR, false, LandmarkStyle.FORT_DOME, TreeStyle.BANYAN,
            Color(0xFF6E6254), Color(0xFF9C8F80), Color(0xFF6F8A47), Color(0xFF5C7338), Color(0xFF34353A), 0.8f, 0.6f, 52),
        StateRouteSpec("AP", "Andhra Pradesh", "Vizag → Araku Valley", IndianRegion.SOUTH, 4000f,
            listOf("RK Beach Rd", "Kothavalasa", "Borra Caves", "Coffee Ridge", "Araku Valley"),
            WeatherMode.FOG, false, LandmarkStyle.TEA_HILLS, TreeStyle.PALM,
            Color(0xFF2D6052), Color(0xFF5F9387), Color(0xFF42844B), Color(0xFF336A3A), Color(0xFF2E343B), 1.2f, 1.1f, 58),
        StateRouteSpec("PY", "Puducherry", "White Town → Auroville", IndianRegion.UT, 3000f,
            listOf("New Bus Stand", "Rock Beach", "Mission Street", "Serenity Beach", "Auroville"),
            WeatherMode.CLEAR, false, LandmarkStyle.PALM_COAST, TreeStyle.PALM,
            Color(0xFF327073), Color(0xFF66A4A8), Color(0xFF4A9255), Color(0xFF3B7944), Color(0xFF31363D), 0.7f, 0.4f, 50),

        // NORTHEAST
        StateRouteSpec("AS", "Assam", "Guwahati → Kaziranga", IndianRegion.NORTHEAST, 4000f,
            listOf("ISBT Guwahati", "Saraighat Bridge", "Nagaon Bypass", "Jakhalabandha", "Kaziranga"),
            WeatherMode.RAIN, false, LandmarkStyle.BRIDGE_ARCH, TreeStyle.BAMBOO,
            Color(0xFF245947), Color(0xFF528775), Color(0xFF348249), Color(0xFF276939), Color(0xFF2C343A), 0.95f, 0.75f, 58),
        StateRouteSpec("ML", "Meghalaya", "Shillong → Cherrapunji", IndianRegion.NORTHEAST, 3900f,
            listOf("Police Bazar", "Umiam Lake", "Mawkdok Valley", "Nohkalikai", "Cherrapunji"),
            WeatherMode.RAIN, false, LandmarkStyle.FOREST_FALLS, TreeStyle.PINE,
            Color(0xFF22524D), Color(0xFF527E80), Color(0xFF2E7848), Color(0xFF236038), Color(0xFF2B323A), 1.25f, 1.25f, 66),
        StateRouteSpec("SK", "Sikkim", "Gangtok → Tsomgo Lake", IndianRegion.NORTHEAST, 4100f,
            listOf("SNT Gangtok", "MG Marg Gate", "Hanuman Tok", "Sherathang", "Tsomgo Lake"),
            WeatherMode.SNOW, true, LandmarkStyle.SNOW_PEAKS, TreeStyle.PINE,
            Color(0xFF33555C), Color(0xFF7395A3), Color(0xFF49705C), Color(0xFF385948), Color(0xFF2D333C), 1.35f, 1.4f, 70),
        StateRouteSpec("AR", "Arunachal Pradesh", "Tezpur → Tawang Pass", IndianRegion.NORTHEAST, 4400f,
            listOf("Bhalukpong Gate", "Bomdila View", "Dirang Valley", "Sela Pass", "Tawang"),
            WeatherMode.SNOW, true, LandmarkStyle.SNOW_PEAKS, TreeStyle.PINE,
            Color(0xFF2D5057), Color(0xFF6B8E9B), Color(0xFF446D58), Color(0xFF345645), Color(0xFF2C333B), 1.35f, 1.45f, 72),
        StateRouteSpec("NL", "Nagaland", "Dimapur → Kohima Hornbill", IndianRegion.NORTHEAST, 3800f,
            listOf("Dimapur Hub", "Chumukedima", "Piphema", "Kohima Market", "Kisama Heritage"),
            WeatherMode.FOG, false, LandmarkStyle.TEA_HILLS, TreeStyle.BAMBOO,
            Color(0xFF2F584A), Color(0xFF5E8A7C), Color(0xFF3E7B48), Color(0xFF2F6237), Color(0xFF2F353C), 1.15f, 1.1f, 60),
        StateRouteSpec("MN", "Manipur", "Imphal → Loktak Lake", IndianRegion.NORTHEAST, 3600f,
            listOf("Imphal ISBT", "Bishnupur", "Moirang Gate", "Sendra Point", "Loktak Lake"),
            WeatherMode.AUTO, false, LandmarkStyle.TEA_HILLS, TreeStyle.BAMBOO,
            Color(0xFF2C5C54), Color(0xFF5C8F87), Color(0xFF3E8352), Color(0xFF306A41), Color(0xFF2E353B), 0.95f, 0.8f, 56),
        StateRouteSpec("MZ", "Mizoram", "Aizawl → Reiek Peak", IndianRegion.NORTHEAST, 3700f,
            listOf("Aizawl Zarkawt", "Bawngkawn", "Tlawng Bridge", "Reiek Village", "Reiek Peak"),
            WeatherMode.FOG, false, LandmarkStyle.TEA_HILLS, TreeStyle.BAMBOO,
            Color(0xFF2B5449), Color(0xFF5A857A), Color(0xFF387747), Color(0xFF2B5E37), Color(0xFF2D333B), 1.2f, 1.2f, 60),
        StateRouteSpec("TR", "Tripura", "Agartala → Neermahal", IndianRegion.NORTHEAST, 3500f,
            listOf("Agartala Stand", "Ujjayanta Gate", "Bishalgarh", "Melaghar", "Neermahal Lake"),
            WeatherMode.RAIN, false, LandmarkStyle.FORT_DOME, TreeStyle.BAMBOO,
            Color(0xFF2E5C4E), Color(0xFF5F8E80), Color(0xFF41834C), Color(0xFF336A3C), Color(0xFF2F353B), 0.9f, 0.65f, 54),

        // ISLANDS
        StateRouteSpec("AN", "Andaman & Nicobar", "Port Blair → Havelock Rd", IndianRegion.UT, 3200f,
            listOf("Aberdeen Bazar", "Cellular Jail", "Corbyn's Cove", "Chidiya Tapu", "Radhanagar"),
            WeatherMode.CLEAR, false, LandmarkStyle.PALM_COAST, TreeStyle.PALM,
            Color(0xFF1F6E75), Color(0xFF54A8AF), Color(0xFF3B9357), Color(0xFF2E7945), Color(0xFF2E363E), 0.9f, 0.55f, 64),
        StateRouteSpec("LD", "Lakshadweep", "Kavaratti Lagoon Drive", IndianRegion.UT, 2800f,
            listOf("Kavaratti Jetty", "Lagoon View", "Coral Museum", "Lighthouse", "Agatti Point"),
            WeatherMode.CLEAR, false, LandmarkStyle.PALM_COAST, TreeStyle.PALM,
            Color(0xFF1C7E8C), Color(0xFF58BAC4), Color(0xFF429B63), Color(0xFF32804F), Color(0xFF303840), 0.7f, 0.35f, 68)
    )

    fun routeByCode(code: String): StateRouteSpec =
        routes.firstOrNull { it.code == code } ?: routes.first()
}
