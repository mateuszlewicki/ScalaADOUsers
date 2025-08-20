package adoStructs

import java.util.UUID

final case class GraphUser(
                            subjectKind: String,
                            domain: UUID,
                            principalName: String,
                            mailAddress: Option[String],
                            origin: String,
                            originId: UUID,
                            displayName: String,
                            _links: GraphUserLinksObject,
                            url: String,
                            descriptor: String
                            )
