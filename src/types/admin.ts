export type UserStatus = 'ACTIVE' | 'INACTIVE'

export type SpringPage<T> = {
  content?: T[]
  totalElements?: number
  totalPages?: number
  size?: number
  number?: number
  first?: boolean
  last?: boolean
  numberOfElements?: number
}

export type AdminUserBase = {
  id: string
  identification: string
  tradeName?: string | null
  active: boolean
  primary?: boolean
}

export type AdminUser = {
  id: string
  username: string
  fullName: string
  email: string
  phone?: string | null
  status: UserStatus
  roles: string[]
  createdAt?: string | null
  lastLoginAt?: string | null
  passwordUpdatedAt?: string | null
  bases: AdminUserBase[]
  baseCount?: number
  temporaryPassword?: string | null
}

export type AdminUserPayload = {
  username: string
  fullName: string
  email: string
  phone?: string
  roles: string[]
  baseIds: string[]
  primaryBaseId?: string | null
  temporaryPassword?: string
}

export type AdminUserUpdatePayload = {
  fullName: string
  email: string
  phone?: string
  roles: string[]
}

export type AdminUserBasesPayload = {
  baseIds: string[]
  primaryBaseId?: string | null
}

export type AdminUserFilters = {
  status?: 'ALL' | UserStatus
  role?: string
  term?: string
  baseId?: string
  page?: number
  size?: number
}

export type AdminUserPage = SpringPage<AdminUser>

export type AdminBaseSummary = {
  id: string
  identification: string
  companyName?: string | null
  tradeName?: string | null
  cnpj?: string | null
  type?: string | null
  active?: boolean
  state?: string | null
  city?: string | null
  responsibleName?: string | null
  createdAt?: string | null
  updatedAt?: string | null
  activeUsers: number
}

export type AdminBaseUserSummary = {
  id: string
  username: string
  fullName?: string | null
  email?: string | null
  roles: string[]
  status: UserStatus
  primary: boolean
}

export type AdminBaseFilters = {
  term?: string
  status?: 'ALL' | 'ATIVO' | 'INATIVO'
  uf?: string
  tipo?: string
  page?: number
  size?: number
}

export type AdminBasePage = SpringPage<AdminBaseSummary>
