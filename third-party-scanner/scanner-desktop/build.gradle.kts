plugins {
    kotlin("jvm")
    application
    id("edu.sc.seis.launch4j")
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":scanner-core"))
}

application {
    mainClass.set("com.example.scanner.desktop.MainKt")
}

launch4j {
    mainClassName.set("com.example.scanner.desktop.MainKt")
    outfile.set("CRA-SBOM-Scanner.exe")
    headerType.set("gui")
    jreMinVersion.set("17")
    productName.set("CRA SBOM Scanner")
    fileDescription.set("CRA SBOM Scanner Desktop")
    version.set("0.1.0")
    textVersion.set("0.1.0")
    companyName.set("Codex")
}
