import { useState } from 'react';
import { Box, Paper } from '@mui/material';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';

// Components
import Layout from './components/Layout';
import Sidebar from './components/Sidebar';

// Pages
import LocationsPage from './pages/LocationsPage';
import TransportationsPage from './pages/TransportationsPage';
import RoutesPage from './pages/RoutesPage';

// Context
import { SnackbarProvider } from './contexts/SnackbarContext';

// Create theme
const theme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: '#1976d2',
    },
    secondary: {
      main: '#dc004e',
    },
    background: {
      default: '#f5f5f5',
    },
  },
  typography: {
    fontFamily: '"Roboto", "Helvetica", "Arial", sans-serif',
    h4: {
      fontWeight: 600,
    },
    h5: {
      fontWeight: 500,
    },
  },
  components: {
    MuiPaper: {
      styleOverrides: {
        root: {
          backgroundImage: 'none',
        },
      },
    },
  },
});

function App() {
  const [selectedTab, setSelectedTab] = useState(0);

  const handleTabChange = (event, newValue) => {
    setSelectedTab(newValue);
  };

  const renderTabContent = () => {
    switch (selectedTab) {
      case 0:
        return <LocationsPage />;
      case 1:
        return <TransportationsPage />;
      case 2:
        return <RoutesPage />;
      default:
        return <LocationsPage />;
    }
  };

  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <SnackbarProvider>
        <Layout>
          <Sidebar value={selectedTab} onChange={handleTabChange} />
          <Box sx={{ 
            flex: 1, 
            p: 2,
            display: 'flex',
            flexDirection: 'column'
          }}>
            <Paper sx={{ 
              flex: 1,
              borderRadius: 2,
              overflow: 'hidden',
              backgroundColor: 'rgba(255, 255, 255, 0.95)',
              backdropFilter: 'blur(10px)',
              boxShadow: '0 8px 32px rgba(0,0,0,0.1)'
            }}>
              {renderTabContent()}
            </Paper>
          </Box>
        </Layout>
      </SnackbarProvider>
    </ThemeProvider>
  );
}

export default App;
