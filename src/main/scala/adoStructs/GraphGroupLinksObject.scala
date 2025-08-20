package adoStructs

final case class GraphGroupLinksObject( self: GraphLink,
                             memberships: GraphLink,
                             membershipState: GraphLink,
                             storageKey: GraphLink
                           )