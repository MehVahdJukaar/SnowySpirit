plugins {
    id("com.possible-triangle.neoforge")
}

neoforge {
    dependOn(project(":common"))
    accessWidener(project(":common"))
}

val moonlight_version: String by extra
val supplementaries_version: String by extra
val polytone_version: String by extra
val codecui_version: String by extra

dependencies {
    compileOnly("net.mehvahdjukaar:supplementaries-common:${supplementaries_version}") { isTransitive = false }
    modImplementation("net.mehvahdjukaar:moonlight-neoforge:${moonlight_version}")
    accessTransformers("net.mehvahdjukaar:moonlight-neoforge:${moonlight_version}")
    modCompileOnly("net.mehvahdjukaar:polytone-neoforge:${polytone_version}")
    modRuntimeOnly("net.mehvahdjukaar:codecui-neoforge:${codecui_version}")

//    modImplementation("net.mehvahdjukaar:supplementaries-neoforge:${supplementaries_version}") {
//        exclude(group = "com.github.bawnorton.mixinsquared")
//    }
//    modImplementation("maven.modrinth:entity-model-features:3.3.12-neoforge-1.21")
//    modCompileOnly("maven.modrinth:lootr:SPOrIzX8")
//    modImplementation("maven.modrinth:entitytexturefeatures:7.2.7-neoforge-1.21")

//    modCompileOnly("curse.maven:jei-238222:5846880")
//    modCompileOnly("curse.maven:farmers-delight-398521:5772720")
//    modCompileOnly("curse.maven:quark-243121:8146177")
//    modCompileOnly("curse.maven:zeta-968868:7980010")
    modCompileOnly("curse.maven:serene-seasons-291874:6182596")
//    modCompileOnly("curse.maven:biomes-o-plenty-220318:4683058")
//    modCompileOnly("curse.maven:terrablender-563928:4647094")
//    modCompileOnly("curse.maven:configured-457570:5180900")
    // 3.3.x crashes without create on neoforge
//    modRuntimeOnly("maven.modrinth:dramatic-doors:y70qyPca")
//    modRuntimeOnly("maven.modrinth:alexs-caves-unofficial-port:pC1MYhqR")
//    modRuntimeOnly("maven.modrinth:citadel-1.21.1-port:mIylVpkN")
//    modRuntimeOnly("net.mehvahdjukaar:smooth_animations-neoforge:1.21.1-1.1.0")

}