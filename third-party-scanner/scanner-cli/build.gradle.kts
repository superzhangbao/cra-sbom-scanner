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
    mainClass.set("com.example.scanner.cli.MainKt")
}

launch4j {
    mainClassName.set("com.example.scanner.cli.MainKt")
    outfile.set("CRA-SBOM-Scanner-CLI.exe")
    headerType.set("console")
    jreMinVersion.set("17")
    productName.set("CRA SBOM Scanner CLI")
    fileDescription.set("CRA SBOM Scanner CLI")
    version.set("0.1.0")
    textVersion.set("0.1.0")
    companyName.set("Codex")
}
