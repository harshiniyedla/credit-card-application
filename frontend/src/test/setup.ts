import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'

afterEach(cleanup)
// Like Chrome, where scrollTo returns a promise
window.scrollTo = (() => Promise.resolve()) as unknown as typeof window.scrollTo

// jsdom does not have this. The landing page uses it to animate parts as they scroll into view.
window.IntersectionObserver = class {
  observe() {}
  unobserve() {}
  disconnect() {}
} as unknown as typeof IntersectionObserver
