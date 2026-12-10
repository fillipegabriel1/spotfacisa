export interface StudySession {
  id: string;
  title: string;
  description?: string;
  startsAt: string;
  durationMinutes: number;
  modality: 'IN_PERSON' | 'ONLINE';
  locationOrLink?: string;
  capacity: number;
  participantCount: number;
  status: string;
  isParticipant: boolean;
  isCreator: boolean;
}

export interface PlaylistTrack {
  title: string;
  artist?: string;
  provider?: string;
  externalUrl: string;
}

export interface Playlist {
  id: string;
  title: string;
  context: string;
  description?: string;
  visibility: 'PRIVATE' | 'COMMUNITY' | 'PUBLIC';
  tracks: PlaylistTrack[];
}

export interface CampusEvent {
  id: string;
  title: string;
  description?: string;
  startsAt: string;
  location: string;
  rules?: string;
  organizerDisplayName?: string;
  visibility: 'COMMUNITY' | 'PUBLIC';
  status?: string;
}

export type ProfileVisibility = 'PRIVATE' | 'COMMUNITY' | 'PUBLIC';

export interface StudentProfile {
  id: string;
  displayName: string;
  course?: string;
  period?: string;
  musicInterests?: string;
  subjects?: string;
  studyAvailability?: string;
  visibility: Record<string, ProfileVisibility>;
}
