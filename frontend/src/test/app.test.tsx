import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import App from '@/App'
import { AuthProvider } from '@/context/AuthContext'
import { fakeServer, problem, signedOut } from '@/test/fakeServer'

const maya = { status: 200, body: { id: 7, email: 'maya@example.com' } }
const profile = { status: 200, body: { id: 1, fullName: 'Maya Iyer', phone: '+12025550142', dateOfBirth: '1994-05-12', address: '12 Sample Street' } }
const application = {
  id: 42, referenceNo: 'RF-1127', status: 'APPROVED', employmentType: 'SALARIED', employerName: 'Example Corp', annualSalary: 240000,
  existingCardCount: 0, documentType: 'PASSPORT', documentLast4: '4567', submittedAt: '2026-12-31T05:00:00Z', creditScore: 500,
  cardType: 'PLATINUM', creditLimit: 40000, decisionReason: 'Your annual salary is above $200,000', decidedAt: '2026-12-31T05:00:01Z',
}
const list = (...items: object[]) => ({ status: 200, body: { items, page: 0, size: 10, totalItems: items.length, totalPages: 1 } })
const card = { cardType: 'PLATINUM', maskedNumber: '**** **** **** 4821', creditLimit: 40000, expiryDate: '2031-12-31', status: 'PENDING_PIN', detailsAvailable: true }

function open(address: string) {
  render(<MemoryRouter initialEntries={[address]}><AuthProvider><App /></AuthProvider></MemoryRouter>)
  return userEvent.setup()
}
const button = (name: string | RegExp) => screen.findByRole('button', { name }, { timeout: 4000 })
const heading = (name: string | RegExp) => screen.findByRole('heading', { name }, { timeout: 4000 })

describe('login and registration', () => {
  it('sends a visitor to login, then back to the page they wanted, with a CSRF token', async () => {
    const sent = fakeServer({ 'GET /auth/me': signedOut, 'POST /auth/login': maya, 'GET /customers/me': profile })
    const user = open('/profile')
    await user.type(await screen.findByLabelText('Email address'), 'maya@example.com')
    await user.type(screen.getByLabelText('Password'), 'Sample-pass-1')
    await user.click(await button('Sign in'))

    await heading('My profile')
    expect(sent.find((request) => request.url === '/auth/login')).toMatchObject({ csrf: 'token-1', body: { email: 'maya@example.com', password: 'Sample-pass-1' } })
  })

  it('explains a wrong password and empties only the password field', async () => {
    fakeServer({ 'GET /auth/me': signedOut, 'POST /auth/login': problem(401, 'INVALID_LOGIN', 'Wrong email or password') })
    const user = open('/login')
    await user.type(await screen.findByLabelText('Email address'), 'maya@example.com')
    await user.type(screen.getByLabelText('Password'), 'wrong')
    await user.click(await button('Sign in'))

    expect(await screen.findByRole('alert')).toHaveTextContent('Wrong email or password')
    expect(screen.getByLabelText('Password')).toHaveValue('')
    expect(screen.getByLabelText('Email address')).toHaveValue('maya@example.com')
  })

  it('gets a new CSRF token and tries once more when the old one has expired', async () => {
    let tokens = 0
    const sent = fakeServer({
      'GET /auth/me': signedOut,
      'GET /auth/csrf': () => ({ status: 200, body: { headerName: 'X-CSRF-TOKEN', token: `token-${++tokens}` } }),
      'POST /auth/login': ({ csrf }) => (csrf === 'token-2' ? maya : problem(403, 'CSRF_TOKEN_INVALID', 'Expired')),
    })
    const user = open('/login')
    await user.type(await screen.findByLabelText('Email address'), 'maya@example.com')
    await user.type(screen.getByLabelText('Password'), 'Sample-pass-1')
    await user.click(await button('Sign in'))

    await heading('Welcome to Royal Finance')
    expect(sent.filter((request) => request.url === '/auth/login')).toHaveLength(2)
  })

  it('checks the registration form before sending, and shows a used email beside the field or above the button', async () => {
    const sent = fakeServer({ 'GET /auth/me': signedOut, 'POST /auth/register': problem(409, 'EMAIL_ALREADY_USED', 'This email is already registered') })
    const user = open('/register')
    await user.click(await button('Create account'))
    expect(await screen.findByText('Enter your email address')).toBeVisible()
    expect(sent.some((request) => request.method === 'POST')).toBe(false)

    await user.type(screen.getByLabelText('Email address'), 'maya@example.com')
    await user.type(screen.getByLabelText('Password'), 'Sample-pass-1')
    await user.type(screen.getByLabelText('Confirm password'), 'Sample-pass-1')
    await user.click(await button('Create account'))
    expect(await screen.findByText('This email is already registered')).toBeVisible()
  })
})

describe('application form', () => {
  it('goes through all steps, sends clean values and shows the dashboard', async () => {
    let submitted = false
    const sent = fakeServer({
      'GET /auth/me': maya,
      'GET /applications': () => (submitted ? list(application) : list()),
      'GET /cards/me': () => (submitted ? { status: 200, body: card } : problem(404, 'NOT_FOUND', 'No card')),
      'POST /applications': () => { submitted = true; return { status: 201, body: application } },
    })
    const user = open('/apply')
    await user.click(await button('Save and continue'))
    expect(await screen.findByText('Enter your full name')).toBeVisible()

    await user.type(screen.getByLabelText('Full name'), 'Maya Iyer')
    await user.type(screen.getByLabelText('Phone number'), '+1 (202) 555-0142')
    await user.type(screen.getByLabelText('Date of birth'), '1994-05-12')
    await user.type(screen.getByLabelText('Address'), '12 Sample Street')
    await user.click(await button('Save and continue'))

    await user.click(await button('Save and continue'))
    expect(await screen.findByText('Enter your employer name')).toBeVisible()
    expect(screen.getByText('Enter your annual salary')).toBeVisible()
    await user.type(screen.getByLabelText('Employer name'), 'Example Corp')
    await user.type(screen.getByLabelText('Annual salary in US dollars'), '240000')
    expect(screen.getByLabelText('Annual salary in US dollars')).toHaveValue('240,000')
    expect(await screen.findByText('Platinum card')).toBeVisible()
    await user.click(await button('Save and continue'))

    await user.type(await screen.findByLabelText('Identity document ID'), 'x12-345 67')
    await user.click(await button('Save and continue'))
    await user.click(await button('Submit application'))

    await heading('Your Platinum card is ready')
    expect(sent.find((request) => request.method === 'POST')?.body).toEqual({
      fullName: 'Maya Iyer', phone: '+12025550142', dateOfBirth: '1994-05-12', address: '12 Sample Street', employmentType: 'SALARIED',
      employerName: 'Example Corp', annualSalary: 240000, existingCardCount: 0, documentType: 'PASSPORT', documentNumber: 'X1234567',
    })
  }, 20_000)
})

describe('card and PIN', () => {
  it('shows the details once and sets a PIN', async () => {
    let status = 'PENDING_PIN'
    let shown = false
    const sent = fakeServer({
      'GET /auth/me': maya, 'GET /applications': list(application),
      'GET /cards/me': () => ({ status: 200, body: { ...card, status, detailsAvailable: !shown } }),
      'POST /cards/me/details': () => { shown = true; return { status: 200, body: { cardNumber: '9999123412344821', firstTimePin: '8402' } } },
      'POST /cards/me/pin/setup': () => { status = 'ACTIVE'; return { status: 204 } },
    })
    const user = open('/card/pin-setup')
    await user.click(await button('Show them now'))
    expect(await screen.findByText('9999 1234 1234 4821')).toBeVisible()

    await user.type(screen.getByLabelText('Card number'), '9999123412344821')
    await user.type(screen.getByLabelText('First-time PIN'), '8402')
    await user.type(screen.getByLabelText('Identity document ID'), 'X1234567')
    await user.type(screen.getByLabelText('New PIN'), '1234')
    await user.type(screen.getByLabelText('Confirm new PIN'), '1234')
    await user.click(await button('Save my PIN'))
    expect(await screen.findByText(/easy to guess/)).toBeVisible()
    expect(sent.some((request) => request.url === '/cards/me/pin/setup')).toBe(false)

    for (const label of ['New PIN', 'Confirm new PIN']) {
      await user.clear(screen.getByLabelText(label))
      await user.type(screen.getByLabelText(label), '2580')
    }
    await user.click(await button('Save my PIN'))
    await heading('Your card is active')
    expect(screen.queryByText('9999 1234 1234 4821')).toBeNull()
  }, 20_000)

  it('shows the lock message after too many wrong PINs', async () => {
    fakeServer({
      'GET /auth/me': maya, 'GET /applications': list(application), 'GET /cards/me': { status: 200, body: { ...card, status: 'ACTIVE' } },
      'POST /cards/me/pin/change': problem(423, 'PIN_LOCKED', 'Too many wrong tries. Please try again in 15 minutes'),
    })
    const user = open('/card/pin-change')
    await user.type(await screen.findByLabelText('Current PIN', {}, { timeout: 4000 }), '9753')
    await user.type(screen.getByLabelText('New PIN'), '2580')
    await user.type(screen.getByLabelText('Confirm new PIN'), '2580')
    await user.click(await button('Change my PIN'))
    expect(await screen.findByRole('alert')).toHaveTextContent('15 minutes')
  })
})

it('starts the demo with one click, and a second try does not create another account', async () => {
  let failed = false
  const demo = (request: { body: unknown }) => ({ status: 200, body: { id: 9, email: (request.body as { email: string }).email } })
  const sent = fakeServer({
    'GET /auth/me': signedOut, 'POST /auth/register': demo, 'POST /auth/login': demo,
    'POST /applications': () => {
      if (failed) return { status: 201, body: application }
      failed = true
      return problem(503, 'SERVICE_UNAVAILABLE', 'Please try again in a moment')
    },
    'GET /applications': list(application), 'GET /cards/me': { status: 200, body: card },
  })
  const user = open('/')
  await user.click(await button('Try demo'))
  expect(await screen.findByRole('alert')).toHaveTextContent('Please try again in a moment')
  await user.click(await button('Try demo'))

  expect(await screen.findByText('DEMO12345', {}, { timeout: 4000 })).toBeVisible()
  expect(sent.filter((request) => request.url === '/auth/register')).toHaveLength(1)
  expect(sent.filter((request) => request.method === 'POST' && request.url === '/applications')).toHaveLength(2)
}, 20_000)

it('goes back to login with an explanation when the session ends', async () => {
  let loggedIn = true
  fakeServer({
    'GET /auth/me': maya,
    'GET /customers/me': profile,
    'PUT /customers/me': () => (loggedIn ? profile : signedOut),
  })
  const user = open('/profile')
  await user.type(await screen.findByLabelText('Address', {}, { timeout: 4000 }), ' 9')
  loggedIn = false
  await user.click(await button('Save changes'))
  await waitFor(() => expect(screen.getByText(/your session ended/)).toBeVisible())
})
