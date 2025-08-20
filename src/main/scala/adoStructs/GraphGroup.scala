package adoStructs

import java.util.UUID


final case class GraphGroup(subjectKind: String,
                      description:String,
                      domain: String,
                      principalName: String,
                      mailAddress: Option[String],
                      origin: String,
                      originId: UUID,
                      displayName: String,
                      _links: GraphGroupLinksObject,
                      url: String,
                      descriptor:String
                     )