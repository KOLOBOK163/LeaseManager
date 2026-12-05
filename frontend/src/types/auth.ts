export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username?: string
  password: string
  email?: string
  fullName?: string
  phoneNumber?: string
  inviteToken?: string
}

export interface AuthResponse {
  accessToken: string
  tokenType: string
  userId: number
  username: string
  role: string
}

export interface KeycloakToken {
  access_token: string
  expires_in: number
  refresh_expires_in: number
  refresh_token: string
  token_type: string
  issued_at: number
  not_before: number
  scope: string
  session_state: string
  client_id: string
  alt_security_status: boolean
  preferred_username: string
  email: string
  realm_access: {
    roles: string[]
  }
  resource_access?: Record<string, {
    roles: string[]
  }>
}
