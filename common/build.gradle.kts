plugins {
    id("com.possible-triangle.common")
}

common {
    //pinned so the build doesn't need to hit maven.neoforged.net to list versions
    neoformVersion = "26.1.2-1"
    accessWidener()
}

val moonlight_version: String by extra
val supplementaries_version: String by extra
val polytone_version: String by extra

dependencies {
    compileOnly("net.mehvahdjukaar:supplementaries-common:${supplementaries_version}") { isTransitive = false }

    modCompileOnly("net.mehvahdjukaar:moonlight-neoforge:${moonlight_version}@jar")
    accessTransformers("net.mehvahdjukaar:moonlight-neoforge:${moonlight_version}")
    modCompileOnly("net.mehvahdjukaar:polytone-common:${polytone_version}")

//    modCompileOnly("net.mehvahdjukaar:supplementaries-common:${supplementaries_version}")

//    modCompileOnly("curse.maven:farmers-delight-398521:5772720")
//    modCompileOnly("curse.maven:quark-243121:8146177")
//    modCompileOnly("curse.maven:zeta-968868:7980010")
//    modCompileOnly("maven.modrinth:entity-model-features:3.3.12-fabric-1.21")
//    modCompileOnly("maven.modrinth:lootr:SPOrIzX8")
//    modCompileOnly("maven.modrinth:entitytexturefeatures:7.2.7-fabric-1.21")
}