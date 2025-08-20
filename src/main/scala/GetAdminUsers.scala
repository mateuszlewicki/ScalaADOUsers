package pl.mateuszlewicki.devopsusers
import sttp.client3.*
import sttp.client3.circe.*
import io.circe.generic.auto.*
import io.circe._, io.circe.parser._
import mail._

import java.util.UUID

case class HttpBinResponse(origin: String, headers: Map[String, String])
case class GraphGroup(subjectKind: String,
                      description:String,
                      domain: String,
                      principalName: String,
                      mailAddress: Option[String],
                      origin: String,
                      originId: UUID,
                      displayName: String,
                      _links: GraphLinksObject,
                      url: String,
                      descriptor:String
                     )
case class GraphGroupList(count:Int,
                          value: List[GraphGroup]
                         )
case class GraphLinksObject( self: GraphLink,
                             memberships: GraphLink,
                             membershipState: GraphLink,
                             storageKey: GraphLink
                           )
case class GraphLink(href: String)

@main def getAdminUsers() =
  val pat: String = "<PAT>"
  val organization: String = "<ORG>"
  val secGroup: String = "<SECURITY GROUP>"
  val admins = List(
    "<LIST OF ADMINS>")

  val groupId: UUID = getGroupId(getGraphGroup(organization,secGroup, pat))

  val usersRequest = basicRequest
    .auth.basic("",pat)
    .get(uri"https://vsaex.dev.azure.com/$organization/_apis/GroupEntitlements/$groupId/members?api-version=6.0-preview.1")
    .response(asBoth(asJson[Json],asStringAlways))
//
  val backend = HttpURLConnectionBackend()
  val response = usersRequest.send(backend)
  val (json, raw) = response.body
  println("RAW: "+raw)
  val nonAdminUsers = json match
    case Left(error) => throw error
    case Right(data) =>
//      var cnt = data.hcursor.downField("count").focus.get.asNumber
      val list = data.hcursor
        .downField("members")
        .focus
        .flatMap(_.asArray)
        .getOrElse(Vector.empty)
//      println("cnt: " + cnt)
      println("MEMBERS: " + list.length)
      list.filter(  j => !(admins.exists(j.hcursor.downField("user").downField("mailAddress").focus.get.asString.toString.toLowerCase().contains)))
  println("FILTERED: " + nonAdminUsers.length)
  nonAdminUsers.foreach( j => println(j.hcursor.downField("user").downField("displayName").focus.get.toString))
//  println("List: " + nonAdminUsers)
  println("URL: " + response.request.uri)
  send a new Mail (
    from = "noreply.devops@company" -> "Devops test",
    to = "<DESTINATION>" :: Nil,
    subject = "Scala mail test",
    message = nonAdminUsers.toString
  )
  println("Sent!")


  // response.body: by default read int

def getGraphGroup(organization: String,principalName: String = "",pat:String): GraphGroup =
  val listGroupsRequest = basicRequest
    .auth.basic("",pat)
    .get(uri"https://vssps.dev.azure.com/$organization/_apis/graph/groups?api-version=6.0-preview.1")
    .response(asBoth(asJson[GraphGroupList],asStringAlways))
  val backend = HttpURLConnectionBackend()
  val response = listGroupsRequest.send(backend)
  val (json, raw) = response.body
  json match
    case Left(error) => throw error
    case Right(data) =>
      val list = data.value
      list.filter(_.principalName == s"[$organization]\\$principalName").head

def getGroupId(group: GraphGroup): UUID = group.originId
