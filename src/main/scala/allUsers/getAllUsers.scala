package allUsers
import adoApi.ApiV60

import java.util.UUID

import sttp.client3.*
import sttp.client3.circe.*
import io.circe.generic.auto.*
import io.circe._, io.circe.parser._
import adoStructs.GraphTraversalDirection

@main def getAllUsers =
    val pat: String = "<PAT>"
    val organization: String = "<ORG>"
    val secGroup: String = "<SECURITY_GROUP>"

    val api = ApiV60(organization = organization, pat = pat)

    val subjectDescriptor: String = api.getGraphGroupSubjectDescriptor(api.findGraphGroup(secGroup))

    val graphMembershipList = api.getGraphMembership(subjectDescriptor,GraphTraversalDirection.Down).value
    // TODO: Universal descriptor
    graphMembershipList.foreach( gm => println(api.getGraphUser(gm.memberDescriptor).principalName))
    // println(graphMembershipList)
