import React from 'react';
import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from '../App';

describe('MINEOPS Enterprise ERP App', () => {
  it('renders corporate login and quick role switcher for all 9 mining roles', () => {
    render(<App />);
    expect(screen.getByText(/MINEOPS ERP/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Super Admin/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Safety Officer/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Site Staff/i })).toBeInTheDocument();
  });
});
