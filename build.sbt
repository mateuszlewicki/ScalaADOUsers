ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.1.1"

lazy val root = (project in file("."))
  .settings(
    name := "DevOpsUsers",
    idePackagePrefix := Some("pl.mateuszlewicki.devopsusers")
  )
//libraryDependencies += "com.softwaremill.sttp.client3" %% "circe" % "3.5.1"
libraryDependencies ++= List(
  "com.softwaremill.sttp.client3" %% "circe" % "3.5.1",
  "io.circe" %% "circe-generic" % "0.14.1",
  // "io.circe" %% "circe-optics_2.13" % "0.14.1",
  "org.apache.commons" % "commons-email" % "1.5"
)
