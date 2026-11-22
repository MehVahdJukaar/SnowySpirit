plugins {
    id("com.possible-triangle.fabric")
}

fabric {
    dependOn(project(":common"))
    accessWidener(project(":common"))
}

val moonlight_version: String by extra
val supplementaries_version: String by extra
val polytone_version: String by extra
val codecui_version: String by extra
val fabric_api_version: String by extra

dependencies {
    compileOnly("net.mehvahdjukaar:supplementaries-common:${supplementaries_version}") { isTransitive = false }
    modImplementation("net.fabricmc.fabric-api:fabric-api:${fabric_api_version}")
    modImplementation("net.mehvahdjukaar:moonlight-fabric:${moonlight_version}")
    modCompileOnly("net.mehvahdjukaar:polytone-fabric:${polytone_version}")
    modRuntimeOnly("net.mehvahdjukaar:codecui-fabric:${codecui_version}")

//    modCompileOnly("net.mehvahdjukaar:supplementaries-fabric:${supplementaries_version}") {
//        exclude(group = "net.mehvahdjukaar", module = "moonlight-fabric")
//    }

//    modCompileOnly("curse.maven:yacl-667299:4574163")
    modCompileOnly("com.terraformersmc:modmenu:18.0.0")
//    modCompileOnly("curse.maven:fabric-seasons-413523:4576886")
//    modCompileOnly("curse.maven:farmers-delight-fabric-482834:4061213")
//    compileOnly("curse.maven:quark-243121:8146177")
//    compileOnly("curse.maven:zeta-968868:7980010")
//    modImplementation("maven.modrinth:entity-model-features:3.3.12-fabric-1.21")
//    modCompileOnly("maven.modrinth:lootr:nar56EsW")
//    modImplementation("maven.modrinth:entitytexturefeatures:7.2.7-fabric-1.21")

//    modRuntimeOnly("maven.modrinth:sodium:mc1.21.1-0.8.12-fabric")
//    modRuntimeOnly("maven.modrinth:dramatic-doors:X5oMCwaA")
}