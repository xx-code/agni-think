import type { GetProfileResponse } from "../api/profile";

export type Profile = Omit<GetProfileResponse, 'cfoAiAgentId' | 'aiCfoAgentId'> & {
    aiCfoAgentId?: string
}

export type FormProfile = Omit<Profile, 'id'>
