package pl.mateuszlewicki.devopsusers
import sttp.client3.*
import sttp.client3.circe.*
import io.circe.generic.auto.*
import io.circe._, io.circe.parser._
import mail._

import java.util.UUID

import adoApi.ApiV60





@main def getAndRemoveAdminUsers() =
  val pat: String = "<PAT>"
  val organization: String = "<ORG>"
  val secGroup: String = "<SECURITY GROUP>"
  val admins = List(
    "<LIST OF ADMINS>")

  val api = ApiV60(organization,pat)

  val groupId: UUID = api.getGraphGroupId(api.getGraphGroup(secGroup))

  val usersRequest = basicRequest
    .auth.basic("",pat)
    .get(uri"https://vsaex.dev.azure.com/$organization/_apis/GroupEntitlements/$groupId/members?api-version=6.0-preview.1")
    .response(asBoth(asJson[Json],asStringAlways))
//
  val backend = HttpURLConnectionBackend()
  val response = usersRequest.send(backend)
  val (json, raw) = response.body
  val nonAdminUsers = json match
    case Left(error) => throw error
    case Right(data) =>
      val list = data.hcursor
        .downField("members")
        .focus
        .flatMap(_.asArray)
        .getOrElse(Vector.empty)

      list.filter(  j => !(admins.exists(j.hcursor.downField("user").downField("mailAddress").focus.get.asString.toString.toLowerCase().contains)))

  // nonAdminUsers.foreach( j => println(j.hcursor.downField("user").downField("mailAddress").focus.get.toString+";"))
  // nonAdminUsers.foreach( j => (api.removeUserFromGroup(organization,j.hcursor.downField("id").focus.get.toString.replaceAll("\"",""),groupId,pat)))
  // println("nonAdminUsers removed")


  // response.body: by default read int
