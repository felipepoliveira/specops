import { BrowserRouter, Navigate, Route, Routes } from "react-router"

import { AppLayout } from "@/components/app-layout"
import { NotFound } from "@/components/not-found"
import { RequireAuth } from "@/components/require-auth"
import CreateAccountPage from "@/pages/create-account/page"
import LoginPage from "@/pages/login/page"
import OrganizationInvitePage from "@/pages/organization-invite/page"
import OrganizationLayout from "@/pages/organizations/[organizationUuid]/layout"
import OrganizationMemberInvitePage from "@/pages/organizations/[organizationUuid]/member-invites/[inviteUuid]/page"
import OrganizationMemberInvitesPage from "@/pages/organizations/[organizationUuid]/member-invites/page"
import OrganizationMembersPage from "@/pages/organizations/[organizationUuid]/members/page"
import OrganizationsPage from "@/pages/organizations/page"

// Roteador principal: toda rota da aplicação é declarada aqui.
// Convenção de organização: a página da rota /<rota> fica em
// src/pages/<rota>/page.tsx (ex.: /login -> src/pages/login/page.tsx).
// Parâmetros de rota viram pastas [param] (ex.: :organizationUuid ->
// [organizationUuid]); layout.tsx na pasta envolve as sub-rotas.
export function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Públicas */}
        <Route path="/login" element={<LoginPage />} />
        <Route path="/create-account" element={<CreateAccountPage />} />
        {/* Link de e-mail: trata sozinha os estados logado / não logado */}
        <Route
          path="/organization-invite"
          element={<OrganizationInvitePage />}
        />

        {/* Autenticadas */}
        <Route
          element={
            <RequireAuth>
              <AppLayout />
            </RequireAuth>
          }
        >
          <Route index element={<Navigate to="/organizations" replace />} />
          <Route path="/organizations" element={<OrganizationsPage />} />
          <Route
            path="/organizations/:organizationUuid"
            element={<OrganizationLayout />}
          >
            <Route index element={<Navigate to="members" replace />} />
            <Route path="members" element={<OrganizationMembersPage />} />
            <Route
              path="member-invites"
              element={<OrganizationMemberInvitesPage />}
            />
            <Route
              path="member-invites/:inviteUuid"
              element={<OrganizationMemberInvitePage />}
            />
          </Route>
        </Route>

        <Route path="*" element={<NotFound />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
