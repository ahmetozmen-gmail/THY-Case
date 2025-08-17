import { Box, Typography, Container } from '@mui/material';

const Layout = ({ children }) => {
  return (
    <Box sx={{ 
      minHeight: '100vh',
      background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
      display: 'flex',
      flexDirection: 'column'
    }}>
      <Box sx={{ 
        backgroundColor: 'rgba(255, 255, 255, 0.1)',
        backdropFilter: 'blur(10px)',
        py: 2,
        borderBottom: '1px solid rgba(255, 255, 255, 0.2)'
      }}>
        <Container maxWidth="xl">
          <Typography 
            variant="h4" 
            component="h1" 
            sx={{ 
              color: 'white',
              fontWeight: 'bold',
              textAlign: 'center',
              textShadow: '0 2px 4px rgba(0,0,0,0.3)'
            }}
          >
            THY Transportation Management System
          </Typography>
        </Container>
      </Box>

      <Box sx={{ flex: 1, display: 'flex' }}>
        {children}
      </Box>
    </Box>
  );
};

export default Layout;
