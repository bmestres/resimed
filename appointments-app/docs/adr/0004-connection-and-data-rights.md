# ADR 0004: Connections and the rights to a Resident's appointment data

- **Status:** Accepted
- **Date:** 2026-12-23
- **Scope:** Who can authorize a connection between a Resident and an origin. The authentication of origins stays as in ADR 0001.

## Context

Origins (hospitals, medical centres) send appointments to ResiMed, which shows them in the Care Home's agenda and in the agenda of the Resident's Referent. The appointment data belongs to the Resident. The Referent is often a relative, and being the Referent does not by itself give them any right over that data.

## Decision

1. **A Resident has zero or one Referent; a Referent can have several Residents.** A Resident without a Referent is fully managed in the Care Home's agenda. A Resident can be their own Referent: a normal Referent account linked to their own Resident record, with no extra role.
2. **`Connection` is its own aggregate**, joining one Resident and one origin. It means one thing only: ResiMed receives and manages the data that origin sends about that Resident. Appointments from an origin are accepted only through a valid connection for that patient.
   - **Adding appointments by hand is independent of connections.** Staff can add them to the Care Home's agenda for every Resident, with or without a connection or a Referent, for example when a Resident tells them about an appointment. This needs none of the authorizations below.
3. **Only the person who holds the rights to the data can authorize a connection:**

   | Situation | Who authorizes |
   |---|---|
   | The Referent is the Resident, who is able to decide | The Referent, as it is their own data |
   | The Referent is the legal representative of a dependent Resident | The Referent, once the origin has confirmed the representation |
   | The Referent has no legal powers and the Resident is able to decide | Only the Resident |
   | Nobody can prove the rights, or there is no Referent | Nobody: there is no connection and appointments are added by hand |

4. **The link and the rights are kept separate.** "Is the Referent of" links a Referent and a Resident. The rights are recorded on the connection: who authorized it, when, and on what basis (own data or legal representation). Neither Resident nor Referent has a "can authorize" flag.
5. **A declaration is not enough.** A Referent's own statement that they represent the Resident does not establish a connection, in any authorization mode. The origin is always the one who decides: it is asked whether this person has legal rights over the Resident. Yes allows the authorization, no denies the connection, and without an answer it stays pending.
6. **Showing the appointments to a Referent without legal powers needs a separate authorization from the Resident**, given apart from the one for the connection. One does not imply the other.
7. **Withdrawing** an authorization belongs to the person who holds the rights. Withdrawing one the connection depends on ends the connection; withdrawing the one in point 6 only hides the appointments from that Referent.

## Consequences

- Staff can prepare a manual connection, but never authorize it.
- In the MVP the origins are mocks, so the confirmation of legal representation is simulated. The ingestion endpoint and its checks are real.

## Open points

- **Resident without an account:** how an able Resident who is not their own Referent gives and withdraws the authorization. Until this is decided, no connection is created in that case.
- **Manual appointments and a Referent without legal powers:** whether the Resident's authorization in point 6 also covers appointments added by hand.
- **How the origin is asked in manual mode:** the legal basis, the technical channel, and which data identifies the Referent to the origin (ResiMed does not collect identity documents today). The application will ask through an outbound port, so the MVP can use a mock and a real channel can replace it later.
- **Legal review** of these rules before any real data is used.
