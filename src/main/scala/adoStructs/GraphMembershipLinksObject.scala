package adoStructs

final case class GraphMembershipLinksObject(
                                            self: GraphLink,
                                            member: GraphLink,
                                            container: GraphLink
                                            )