import {
  Box,
  Tabs,
  Tab,
  Paper
} from '@mui/material';
import {
  LocationOn as LocationIcon,
  DirectionsBus as TransportIcon,
  Route as RouteIcon
} from '@mui/icons-material';

const Sidebar = ({ value, onChange }) => {
  return (
    <Box sx={{ 
      width: 280,
      p: 2,
      background: 'rgba(255, 255, 255, 0.05)',
      backdropFilter: 'blur(5px)'
    }}>
      <Paper sx={{ 
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderRadius: 2,
        overflow: 'hidden',
        boxShadow: '0 8px 32px rgba(0,0,0,0.1)'
      }}>
        <Tabs 
          orientation="vertical" 
          value={value} 
          onChange={onChange}
          sx={{
            '& .MuiTab-root': {
              minHeight: 60,
              fontSize: '1rem',
              fontWeight: 500,
              textAlign: 'left',
              alignItems: 'flex-start',
              justifyContent: 'flex-start',
              px: 3,
              py: 2,
              '&.Mui-selected': {
                backgroundColor: 'primary.main',
                color: 'white',
                '& .MuiSvgIcon-root': {
                  color: 'white'
                }
              }
            },
            '& .MuiTabs-indicator': {
              display: 'none'
            }
          }}
        >
          <Tab 
            icon={<LocationIcon />} 
            iconPosition="start"
            label="Locations" 
            value={0}
            sx={{ 
              gap: 2,
              borderBottom: '1px solid rgba(0,0,0,0.1)'
            }}
          />
          <Tab 
            icon={<TransportIcon />} 
            iconPosition="start"
            label="Transportations" 
            value={1}
            sx={{ 
              gap: 2,
              borderBottom: '1px solid rgba(0,0,0,0.1)'
            }}
          />
          <Tab 
            icon={<RouteIcon />} 
            iconPosition="start"
            label="Route Search" 
            value={2}
            sx={{ gap: 2 }}
          />
        </Tabs>
      </Paper>
    </Box>
  );
};

export default Sidebar;
