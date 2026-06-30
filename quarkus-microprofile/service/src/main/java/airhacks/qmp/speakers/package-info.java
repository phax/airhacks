/// # Speakers
/// > Manage speakers and their owned sessions with full lifecycle control.
///
/// ## Boundary
/// - `create-speaker` — register a new speaker
/// - `list-speakers` — retrieve all speakers
/// - `get-speaker` — retrieve a single speaker by ID
/// - `update-speaker` — modify a speaker's details
/// - `delete-speaker` — remove a speaker and cascade-delete their sessions
/// - `add-session` — assign a session to a speaker
/// - `list-sessions` — retrieve all sessions for a speaker
/// - `remove-session` — remove a session from a speaker
///
/// ## Requirements
/// ### R1: Create a speaker
/// - R1.1 — When a name and email are provided, the BC shall create a speaker with a generated ID.
/// - R1.2 — If the email is already registered, then the BC shall reject the request.
/// - R1.3 — If the name or email is missing, then the BC shall reject the request.
///
/// ### R2: List speakers
/// - R2.1 — When speakers are requested, the BC shall return all registered speakers.
///
/// ### R3: Get a speaker
/// - R3.1 — When a valid speaker ID is provided, the BC shall return that speaker.
/// - R3.2 — If the speaker ID does not exist, then the BC shall reject the request.
///
/// ### R4: Update a speaker
/// - R4.1 — When valid fields are provided for an existing speaker, the BC shall update and return the speaker.
/// - R4.2 — If the speaker ID does not exist, then the BC shall reject the request.
/// - R4.3 — If the updated email conflicts with another speaker, then the BC shall reject the request.
///
/// ### R5: Delete a speaker
/// - R5.1 — When a valid speaker ID is provided, the BC shall remove the speaker and all their sessions.
/// - R5.2 — If the speaker ID does not exist, then the BC shall reject the request.
///
/// ### R6: Add a session
/// - R6.1 — When a title is provided for an existing speaker, the BC shall create a session owned by that speaker.
/// - R6.2 — If the speaker ID does not exist, then the BC shall reject the request.
///
/// ### R7: List sessions
/// - R7.1 — When sessions are requested for a valid speaker, the BC shall return all sessions owned by that speaker.
/// - R7.2 — If the speaker ID does not exist, then the BC shall reject the request.
///
/// ### R8: Remove a session
/// - R8.1 — When a valid session ID is provided for an existing speaker, the BC shall remove that session.
/// - R8.2 — If the speaker or session ID does not exist, then the BC shall reject the request.
///
/// ## Entities
/// - Speaker (id, name, email)
/// - Session (id, title)
///
/// ## Out of scope
/// - authentication / authorization
/// - session scheduling or time slots
/// - speaker profile pictures
package airhacks.qmp.speakers;
