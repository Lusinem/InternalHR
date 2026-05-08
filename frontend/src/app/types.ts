export type Role = 'EMPLOYEE' | 'MANAGER' | 'HR_ADMIN' | 'SYSTEM_ADMIN'
export type EmployeeStatus = 'ACTIVE' | 'INACTIVE' | 'ON_LEAVE'
export type EmploymentType = 'FULL_TIME' | 'PART_TIME' | 'CONTRACTOR' | 'INTERN' | 'WORKING_STUDENT'
export type AbsenceType = 'VACATION' | 'SICK_LEAVE' | 'CHILD_SICK_LEAVE' | 'REMOTE_WORK' | 'UNPAID_LEAVE' | 'SPECIAL_LEAVE'
export type AbsenceStatus = 'REQUESTED' | 'APPROVED' | 'REJECTED' | 'CANCELLED'
export type DocumentCategory = 'CONTRACT' | 'CERTIFICATE' | 'POLICY' | 'REFERENCE' | 'OTHER'

export interface UserSummary {
  id: number
  username: string
  displayName: string
  email: string
  employeeId: number | null
  roles: Role[]
}

export interface AuthResponse {
  token: string
  user: UserSummary
}

export interface EmployeeResponse {
  id: number
  employeeId: string
  firstName: string
  lastName: string
  fullName: string
  workEmail: string
  personalEmail?: string | null
  phone?: string | null
  address?: string | null
  birthDate?: string | null
  nationality?: string | null
  startDate: string
  endDate?: string | null
  departmentId?: number | null
  departmentName?: string | null
  teamId?: number | null
  teamName?: string | null
  managerId?: number | null
  managerName?: string | null
  jobTitle: string
  employmentType: EmploymentType
  weeklyWorkingHours: number
  officeLocation?: string | null
  status: EmployeeStatus
  missingProfileData: boolean
}

export interface EmployeeRequest {
  employeeId: string
  firstName: string
  lastName: string
  workEmail: string
  personalEmail?: string | null
  phone?: string | null
  address?: string | null
  birthDate?: string | null
  nationality?: string | null
  startDate: string
  endDate?: string | null
  departmentId?: number | null
  teamId?: number | null
  managerId?: number | null
  jobTitle: string
  employmentType: EmploymentType
  weeklyWorkingHours: number
  officeLocation?: string | null
  status: EmployeeStatus
}

export interface EmployeeOption {
  id: number
  employeeId: string
  fullName: string
  jobTitle: string
}

export interface DepartmentResponse {
  id: number
  name: string
  description: string
}

export interface TeamResponse {
  id: number
  name: string
  description: string
  departmentId: number
  departmentName: string
  managerId?: number | null
  managerName?: string | null
  memberCount: number
}

export interface TeamOverviewResponse {
  team: TeamResponse
  members: EmployeeOption[]
}

export interface AbsenceResponse {
  id: number
  employeeId: number
  employeeName: string
  teamName?: string | null
  type: AbsenceType
  startDate: string
  endDate: string
  days: number
  status: AbsenceStatus
  reason?: string | null
  reviewerName?: string | null
  decisionComment?: string | null
  requestedAt: string
  decidedAt?: string | null
}

export interface AbsenceBalanceResponse {
  employeeId: number
  employeeName: string
  annualAllowanceDays: number
  approvedVacationDays: number
  pendingVacationDays: number
  remainingVacationDays: number
}

export interface TimeEntryResponse {
  id: number
  employeeId: number
  employeeName: string
  entryDate: string
  startTime: string
  endTime: string
  breakMinutes: number
  workedHours: number
  expectedHours: number
  overtimeHours: number
  note?: string | null
}

export interface MonthlyTimeOverview {
  employeeId: number
  employeeName: string
  year: number
  month: number
  totalWorkedHours: number
  expectedHours: number
  overtimeHours: number
  entries: TimeEntryResponse[]
}

export interface DocumentResponse {
  id: number
  employeeId: number
  employeeName: string
  category: DocumentCategory
  title: string
  reference?: string | null
  issueDate?: string | null
  expiryDate?: string | null
  expired: boolean
  expiringSoon: boolean
  notes?: string | null
  createdByName?: string | null
  createdAt: string
}

export interface MissingDocumentResponse {
  employeeId: number
  employeeName: string
  employeeNumber: string
  missingCategory: string
}

export interface DashboardSummary {
  headcount: number
  activeEmployees: number
  absencesThisMonth: number
  pendingApprovals: number
  expiringDocuments: number
  missingEmployeeData: number
  employeesByDepartment: Array<{ department: string; count: number }>
  upcomingContractEndings: Array<{ employeeId: number; employeeName: string; employeeNumber: string; endDate: string; departmentName?: string | null }>
  expiringDocumentItems: DocumentResponse[]
  missingEmployeeDataItems: EmployeeResponse[]
}

export interface NotificationResponse {
  id: number
  title: string
  message: string
  link?: string | null
  read: boolean
  createdAt: string
}

export interface AuditLogResponse {
  id: number
  actor: string
  action: string
  entityType: string
  entityId: string
  timestamp: string
  summary: string
}
