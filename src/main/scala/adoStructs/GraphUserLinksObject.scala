package adoStructs

final case class GraphUserLinksObject(
                                        self: GraphLink,
                                        memberships: GraphLink,
                                        membershipState: GraphLink,
                                        storageKey: GraphLink,
                                        avatar: GraphLink
                                    )