// WHAT: React entry point. WHY: mounts App once. HOW: createRoot + StrictMode.
import React from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import './styles.css';
createRoot(document.getElementById('root')!).render(<React.StrictMode><App/></React.StrictMode>);
