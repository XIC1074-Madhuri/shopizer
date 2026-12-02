import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../App';
import { loadConfig } from '../config';

// AC-1: the Authentication Experience is scaffolded; the app renders its route shell
// using only environment-based configuration.
describe('AC-1 authentication web scaffold', () => {
  it.each([
    ['/login', 'Login Page Shell'],
    ['/forgot-password', 'Forgot Password Page Shell'],
    ['/reset-password/some-token', 'Reset Password Page Shell'],
  ])('renders %s', (path, text) => {
    render(
      <MemoryRouter initialEntries={[path]}>
        <App />
      </MemoryRouter>,
    );
    expect(screen.getByText(text)).toBeInTheDocument();
  });

  it('loads configuration from environment only', () => {
    expect(
      loadConfig({ VITE_API_BASE_URL: 'http://x', VITE_FEATURE_FLAGS_ENABLED: 'true' }),
    ).toEqual({ apiBaseUrl: 'http://x', featureFlagsEnabled: true, analyticsKey: '' });
    expect(loadConfig({}).apiBaseUrl).toBe('');
  });
});
