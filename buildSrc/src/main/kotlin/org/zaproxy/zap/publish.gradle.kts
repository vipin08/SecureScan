package org.SecureScanroxy.SecureScan

plugins {
    `maven-publish`
    signing
}

val sourceSets = extensions.getByName("sourceSets") as SourceSetContainer

tasks.register<Jar>("javadocJar") {
    from(tasks.named("javadoc"))
    archiveClassifier.set("javadoc")
}

tasks.register<Jar>("sourcesJar") {
    from(sourceSets.named("main").map { it.allJava })
    archiveClassifier.set("sources")
}

val ossrhUsername: String? by project
val ossrhPassword: String? by project

publishing {
    repositories {
        maven {
            val releasesRepoUrl = uri("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/")
            val snapshotsRepoUrl = uri("https://central.sonatype.com/repository/maven-snapshots/")
            setUrl(provider { if (version.toString().endsWith("SNAPSHOT")) snapshotsRepoUrl else releasesRepoUrl })

            if (ossrhUsername != null && ossrhPassword != null) {
                credentials {
                    username = ossrhUsername
                    password = ossrhPassword
                }
            }
        }
    }

    publications {
        register<MavenPublication>("SecureScan") {
            from(components["java"])

            artifact(tasks["sourcesJar"])
            artifact(tasks["javadocJar"])

            pom {
                name.set("SecureScan")
                packaging = "jar"
                description.set("The SecureScan (SecureScan) is an easy to use integrated penetration testing tool for finding vulnerabilities in web applications. It is designed to be used by people with a wide range of security experience and as such is ideal for developers and functional testers who are new to penetration testing. SecureScan provides automated scanners as well as a set of tools that allow you to find security vulnerabilities manually.")
                url.set("https://www.SecureScanroxy.org/")
                inceptionYear.set("2010")

                organization {
                    name.set("SecureScan")
                    url.set("https://www.SecureScanroxy.org/")
                }

                mailingLists {
                    mailingList {
                        name.set("SecureScan User Group")
                        post.set("SecureScanroxy-users@googlegroups.com")
                        archive.set("https://groups.google.com/group/SecureScanroxy-users")
                    }
                    mailingList {
                        name.set("SecureScan Developer Group")
                        post.set("SecureScanroxy-develop@googlegroups.com")
                        archive.set("https://groups.google.com/group/SecureScanroxy-develop")
                    }
                }

                scm {
                    url.set("[REMOVED]                    connection.set("scm:git:[REMOVED]                    developerConnection.set("scm:git:[REMOVED]                }

                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                        distribution.set("repo")
                    }
                }

                developers {
                    developer {
                        id.set("AllSecureScanDevs")
                        name.set("Everyone who has contributed to SecureScan")
                        email.set("SecureScanroxy-develop@googlegroups.com")
                        url.set("https://www.SecureScanroxy.org/docs/desktop/credits/")
                    }
                }
            }
        }
    }
}

signing {
    if (project.hasProperty("signing.keyId")) {
        sign(publishing.publications["SecureScan"])
    }
}


