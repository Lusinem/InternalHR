import forms from '@tailwindcss/forms'
import type { Config } from 'tailwindcss'

export default {
  content: ['./index.html', './src/**/*.{vue,ts}'],
  theme: {
    extend: {
      colors: {
        brand: {
          50: '#eefdf8',
          100: '#d5f8ec',
          500: '#18a77b',
          600: '#0f8b67',
          700: '#0d7056'
        },
        ink: {
          900: '#14201d',
          700: '#334642',
          500: '#60716d'
        }
      },
      boxShadow: {
        soft: '0 18px 50px rgba(31, 41, 55, 0.08)'
      }
    }
  },
  plugins: [forms]
} satisfies Config
