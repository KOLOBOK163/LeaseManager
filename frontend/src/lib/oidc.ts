import { UserManager, User, WebStorageStateStore } from 'oidc-client-ts'

const KEYCLOAK_URL = import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8180'
const REALM = import.meta.env.VITE_KEYCLOAK_REALM ?? 'leasemanager'
const CLIENT_ID = 'spa-frontend'
const APP_URL = window.location.origin

const config = {
  authority: `${KEYCLOAK_URL}/realms/${REALM}`,
  client_id: CLIENT_ID,
  redirect_uri: `${APP_URL}/callback`,
  post_logout_redirect_uri: `${APP_URL}/`,
  response_type: 'code' as const,
  scope: 'openid profile email',
  redirect_method: 'GET' as const,
  prompt: 'login',
  automaticSilentRenew: false,
  loadUserInfo: true,
  onTokenExpired: () => {
    console.log('Token expired')
    return Promise.resolve({ access_token: '' })
  },
}

const store = new WebStorageStateStore()
export const userManager = new UserManager({
  ...config,
  userStore: store,
})

export async function initializeOidc(): Promise<User | null> {
  const user = await userManager.getUser()
  if (user && !user.expired) {
    return user
  }
  return null
}

export async function loginOidc(): Promise<void> {

  localStorage.removeItem('oidc.user')
  localStorage.removeItem('oidc.id_token')
  localStorage.removeItem('oidc.access_token')
  localStorage.removeItem('oidc.refresh_token')
  await userManager.signinRedirect()
}

export async function handleCallback(): Promise<User | null> {
  await userManager.signinRedirectCallback()
  return userManager.getUser()
}

export async function logoutOidc(): Promise<void> {
  await userManager.signoutRedirect()
}

export async function getCurrentUser(): Promise<User | null> {
  return userManager.getUser()
}
