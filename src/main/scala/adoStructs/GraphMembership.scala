package adoStructs

final case class GraphMembership(
                                containerDescriptor: String,
                                memberDescriptor: String,
                                _links: GraphMembershipLinksObject
                                )