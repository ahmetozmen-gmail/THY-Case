import { useState, useEffect } from 'react';
import {
  Box,
  Typography,
  Button,
  Card,
  CardContent,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  TextField,
  Chip,
  Alert,
  CircularProgress,
  Divider,
  Paper,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  Accordion,
  AccordionSummary,
  AccordionDetails
} from '@mui/material';
import {
  Search as SearchIcon,
  Flight as FlightIcon,
  DirectionsBus as BusIcon,
  Subway as SubwayIcon,
  LocalTaxi as UberIcon,
  ExpandMore as ExpandMoreIcon,
  Schedule as ScheduleIcon,
  Route as RouteIcon
} from '@mui/icons-material';

const RoutesPage = () => {
  const [locations, setLocations] = useState([]);
  const [transportations, setTransportations] = useState([]);
  const [searchParams, setSearchParams] = useState({
    origin: '',
    destination: '',
    date: ''
  });
  const [routes, setRoutes] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const transportationIcons = {
    FLIGHT: <FlightIcon />,
    BUS: <BusIcon />,
    SUBWAY: <SubwayIcon />,
    UBER: <UberIcon />
  };

  const daysOfWeek = [
    'Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'
  ];

  useEffect(() => {
    async function fetchLocations() {
      const response = await fetch('http://localhost:8080/api/locations');
      const data = await response.json();
      setLocations(data);
    }
    fetchLocations();

    async function fetchTransportations() {
      const response = await fetch('http://localhost:8080/api/transportations');
      const data = await response.json();
      setTransportations(data);
    }
    fetchTransportations();
  }, []);

  const getLocationName = (code) => {
    const location = locations.find(loc => loc.locationCode === code);
    return location ? location.name : code;
  };

  const getDayOfWeek = (dateString) => {
    const date = new Date(dateString);
    return date.getDay(); // 0 = Sunday, 1 = Monday, etc.
  };

  const convertToOurDayFormat = (dayOfWeek) => {
    // Convert JavaScript day (0=Sunday) to our format (1=Monday, 7=Sunday)
    return dayOfWeek === 0 ? 7 : dayOfWeek;
  };

  const isTransportationAvailable = (transportation, date) => {
    if (!date) return true; // If no date specified, show all
    
    const dayOfWeek = getDayOfWeek(date);
    const ourDayFormat = convertToOurDayFormat(dayOfWeek);
    return transportation.operating_days.includes(ourDayFormat);
  };

  const handleSearch = () => {
    if (!searchParams.origin || !searchParams.destination) {
      setError('Please select both origin and destination');
      return;
    }

    if (searchParams.origin === searchParams.destination) {
      setError('Origin and destination must be different');
      return;
    }

    setLoading(true);
    setError('');

    async function fetchRoutes() {
      const response = await fetch(`http://localhost:8080/api/routes/find?origin=${searchParams.origin}&destination=${searchParams.destination}&date=${searchParams.date}`);
      const data = await response.json();
      setRoutes(data.routes);
      setLoading(false);
    }
    fetchRoutes();
  }
  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setSearchParams(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const renderRouteSegment = (segment, index, isLast) => (
    <Box key={index} sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, flex: 1 }}>
        <ListItemIcon sx={{ minWidth: 'auto' }}>
          {transportationIcons[segment.transportationType]}
        </ListItemIcon>
        <Typography variant="body2">
          <strong>{segment.originLocationCode}</strong> → <strong>{segment.destinationLocationCode}</strong>
        </Typography>
        <Chip 
          label={segment.transportationType} 
          size="small"
          color={
            segment.transportationType === 'FLIGHT' ? 'primary' :
            segment.transportationType === 'BUS' ? 'secondary' :
            segment.transportationType === 'SUBWAY' ? 'info' : 'success'
          }
        />
      </Box>
      {!isLast && (
        <Typography variant="body2" color="text.secondary">
          →
        </Typography>
      )}
    </Box>
  );

  const renderAvailabilityInfo = () => {
    if (!searchParams.date) return null;

    const dayOfWeek = getDayOfWeek(searchParams.date);
    const dayName = daysOfWeek[dayOfWeek];

    return (
      <Alert severity="info" sx={{ mb: 2 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <ScheduleIcon />
          <Typography>
            Showing routes available on {dayName}, {new Date(searchParams.date).toLocaleDateString()}
          </Typography>
        </Box>
      </Alert>
    );
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h4" component="h1" sx={{ mb: 3 }}>
        Route Search
      </Typography>

      <Typography variant="body1" sx={{ mb: 3, color: 'text.secondary' }}>
        Search for available routes between locations. Routes will be filtered based on operating days if a date is selected.
      </Typography>

      <Paper sx={{ p: 3, mb: 3 }}>
        <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: 2, mb: 2 }}>
          <FormControl fullWidth>
            <InputLabel>From</InputLabel>
            <Select
              name="origin"
              value={searchParams.origin}
              onChange={handleInputChange}
              label="From"
            >
              {locations.map((location) => (
                <MenuItem key={location.locationCode} value={location.locationCode}>
                  {location.locationCode} - {location.name}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <FormControl fullWidth>
            <InputLabel>To</InputLabel>
            <Select
              name="destination"
              value={searchParams.destination}
              onChange={handleInputChange}
              label="To"
            >
              {locations.map((location) => (
                <MenuItem key={location.locationCode} value={location.locationCode}>
                  {location.locationCode} - {location.name}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <TextField
            name="date"
            label="Travel Date (Optional)"
            type="date"
            value={searchParams.date}
            onChange={handleInputChange}
            InputLabelProps={{
              shrink: true,
            }}
            helperText="Filter by operating days"
          />
        </Box>

        <Button
          variant="contained"
          startIcon={<SearchIcon />}
          onClick={handleSearch}
          disabled={loading}
          sx={{ mt: 2 }}
        >
          {loading ? <CircularProgress size={20} /> : 'Search Routes'}
        </Button>
      </Paper>

      {/* Error Display */}
      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      {/* Availability Info */}
      {renderAvailabilityInfo()}

      {/* Results */}
      {routes.length > 0 && (
        <Box>
          <Typography variant="h5" sx={{ mb: 2, display: 'flex', alignItems: 'center', gap: 1 }}>
            <RouteIcon />
            Found {routes.length} route{routes.length !== 1 ? 's' : ''}
          </Typography>

          {routes.map((route, index) => (
            <Accordion key={index} sx={{ mb: 1 }}>
              <AccordionSummary expandIcon={<ExpandMoreIcon />}>
                <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, width: '100%' }}>
                  <Typography variant="h6">
                    Route {index + 1}
                  </Typography>
                  <Chip 
                    label={`${route.length} step${route.length !== 1 ? 's' : ''}`}
                    size="small"
                    color={route.length === 1 ? 'success' : route.length === 2 ? 'warning' : 'error'}
                  />
                  <Typography variant="body2" color="text.secondary" sx={{ ml: 'auto' }}>
                    {route[0].originLocationCode} → {route[route.length - 1].destinationLocationCode}
                  </Typography>
                </Box>
              </AccordionSummary>
              <AccordionDetails>
                <List dense>
                  {route.map((segment, segmentIndex) => (
                    <ListItem key={segmentIndex} sx={{ px: 0 }}>
                      <ListItemText>
                        <Box sx={{ display: 'flex', flex: 1, alignItems: 'center', gap: 2 }}>
                          <Typography variant="body1" sx={{ minWidth: '60px', fontWeight: 'bold' }}>
                            Step {segmentIndex + 1}:
                          </Typography>
                          {renderRouteSegment(segment, segmentIndex, segmentIndex === route.length - 1)}
                        </Box>
                        <Box sx={{ mt: 1, ml: 8 }}>
                          <Typography variant="body2" color="text.secondary">
                            {getLocationName(segment.originLocationCode)} → {getLocationName(segment.destinationLocationCode)}
                          </Typography>
                          <Typography variant="caption" color="text.secondary">
                            Operating days: {segment.operatingDays.map(day => {
                              const dayNames = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
                              return dayNames[day - 1];
                            }).join(', ')}
                          </Typography>
                        </Box>
                      </ListItemText>
                    </ListItem>
                  ))}
                </List>
              </AccordionDetails>
            </Accordion>
          ))}
        </Box>
      )}

      {/* No results message */}
      {!loading && routes.length === 0 && searchParams.origin && searchParams.destination && !error && (
        <Box sx={{ textAlign: 'center', py: 4 }}>
          <Typography variant="h6" color="text.secondary">
            No routes found
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Try selecting different locations or a different date
          </Typography>
        </Box>
      )}
    </Box>
  );
};

export default RoutesPage;
