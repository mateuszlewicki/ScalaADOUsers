package adoApi
import adoStructs._
import java.util.UUID

import sttp.client3.*
import sttp.client3.circe.*
import io.circe.generic.auto.*
import io.circe._, io.circe.parser._

case class HttpBinResponse(origin: String, headers: Map[String, String])

class ApiV60(var organization: String,var pat:String):
    val httpBackend = HttpURLConnectionBackend()
    val httpRequest = basicRequest.auth.basic("",pat)
    val apiVersion = "6.0-preview.1"

    def getGraphMembership(subjectDescriptor: String, graphTraversalDirection: GraphTraversalDirection = GraphTraversalDirection.Up ): GraphMembershipList = 
        val direction = graphTraversalDirection.toString.toLowerCase
        val graphMembershipRequest = httpRequest
            .get(uri"https://vssps.dev.azure.com/$organization/_apis/graph/Memberships/$subjectDescriptor?direction=$direction&api-version=$apiVersion")
            .response(asJson[GraphMembershipList])
            .send(httpBackend)

        graphMembershipRequest.body match
            case Left(error) => throw error
            case Right(data) => data

    def getAllGraphGroups() : GraphGroupList =
        val listGroupsRequest = httpRequest
            .get(uri"https://vssps.dev.azure.com/$organization/_apis/graph/groups?api-version=$apiVersion")
            .response(asJson[GraphGroupList])
            .send(httpBackend)
        
        listGroupsRequest.body match
            case Left(error) => throw error
            case Right(data) => data

    def findGraphGroup(principalName: String = ""): GraphGroup =
        val graphGroupList = getAllGraphGroups()
        graphGroupList.value
            .filter(_.principalName == s"[$organization]\\$principalName").head


    def getGraphGroupId(group: GraphGroup): UUID = group.originId
    def getGraphGroupSubjectDescriptor(group: GraphGroup): String = group.descriptor

    def removeUserFromGroup(memberId: String,groupId: UUID): String = 
        val delReq = httpRequest
            .delete(uri"https://vsaex.dev.azure.com/$organization/_apis/GroupEntitlements/$groupId/members/$memberId?api-version=$apiVersion")
            .response(asBoth(asJson[HttpBinResponse],asStringAlways))
            .send(httpBackend)

        val (json, raw) = delReq.body
        raw
    
    def getGraphUser(userDescriptor: String): GraphUser = 
        val graphUserRequest = httpRequest
            .get(uri"https://vssps.dev.azure.com/$organization/_apis/graph/users/$userDescriptor?api-version=$apiVersion")
            .response(asJson[GraphUser])
            .send(httpBackend)
        graphUserRequest.body match
            case Left(error) => throw error
            case Right(data) => data
            
    def getGraphGroup(groupDescriptor: String): GraphGroup = 
        val graphUserRequest = httpRequest
            .get(uri"https://vssps.dev.azure.com/$organization/_apis/graph/users/$groupDescriptor?api-version=$apiVersion")
            .response(asJson[GraphUser])
            .send(httpBackend)
        graphUserRequest.body match
            case Left(error) => throw error
            case Right(data) => data


