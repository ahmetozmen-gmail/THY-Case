import { useState, useEffect } from 'react';
import {
  Box,
  Typography,
  Button,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Chip,
  IconButton,
  FormControlLabel,
  Checkbox,
  FormGroup
} from '@mui/material';
import { Add as AddIcon, Edit as EditIcon, Delete as DeleteIcon } from '@mui/icons-material';
import { useSnackbar } from '../contexts/SnackbarContext';

const TransportationsPage = () => {
  const [transportations, setTransportations] = useState([]);
  const [locations, setLocations] = useState([]);
  const [openDialog, setOpenDialog] = useState(false);
  const [editingTransportation, setEditingTransportation] = useState(null);
  const [formData, setFormData] = useState({
    originLocationCode: '',
    destinationLocationCode: '',
    transportationType: '',
    operatingDays: []
  });
  const { showSnackbar } = useSnackbar();

  const transportationTypes = ['FLIGHT', 'BUS', 'SUBWAY', 'UBER'];
  const daysOfWeek = [
    { value: 1, label: 'Monday' },
    { value: 2, label: 'Tuesday' },
    { value: 3, label: 'Wednesday' },
    { value: 4, label: 'Thursday' },
    { value: 5, label: 'Friday' },
    { value: 6, label: 'Saturday' },
    { value: 7, label: 'Sunday' }
  ];


  useEffect(() => {
    async function fetchTransportations() {
      const response = await fetch('http://localhost:8080/api/transportations');
      const data = await response.json();
      setTransportations(data);
    }
    fetchTransportations();

  }, []);

  const getDayLabels = (days) => {
    return days.map(day => {
      const dayInfo = daysOfWeek.find(d => d.value === day);
      return dayInfo ? dayInfo.label.substring(0, 3) : day;
    });
  };

  const handleOpenDialog = (transportation = null) => {
    async function fetchLocations() {
      const response = await fetch('http://localhost:8080/api/locations');
      const data = await response.json();
      setLocations(data);
    }
    fetchLocations();

    if (transportation) {
      setEditingTransportation(transportation);
      setFormData({
        originLocationCode: transportation.originLocationCode,
        destinationLocationCode: transportation.destinationLocationCode,
        transportationType: transportation.transportationType,
        operatingDays: transportation.operatingDays
      });
    } else {
      setEditingTransportation(null);
      setFormData({
        originLocationCode: '',
        destinationLocationCode: '',
        transportationType: '',
        operatingDays: daysOfWeek.map(day => day.value)
      });
    }
    setOpenDialog(true);
  };

  const handleCloseDialog = () => {
    setOpenDialog(false);
    setEditingTransportation(null);
    setFormData({
      originLocationCode: '',
      destinationLocationCode: '',
      transportationType: '',
      operatingDays: daysOfWeek.map(day => day.value)
    });
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleAllDaysChange = () => {
    setFormData(prev => ({
      ...prev,
      operatingDays: prev.operatingDays.length === 7 ? [] : daysOfWeek.map(day => day.value)
    }));
  };

  const handleDayChange = (dayValue) => {
    setFormData(prev => ({
      ...prev,
      operatingDays: prev.operatingDays.includes(dayValue)
        ? prev.operatingDays.filter(day => day !== dayValue)
        : [...prev.operatingDays, dayValue].sort()
    }));
  };

  const handleSubmit = () => {
    if (!formData.originLocationCode || !formData.destinationLocationCode || 
        !formData.transportationType || formData.operatingDays.length === 0) {
      showSnackbar('All fields are required', 'error');
      return;
    }

    if (formData.originLocationCode === formData.destinationLocationCode) {
      showSnackbar('Origin and destination must be different', 'error');
      return;
    }

    if (editingTransportation) {
      handleUpdate(editingTransportation.id);
      return;
    }

    handleAdd();
    handleCloseDialog();
  };


  const handleAdd = () => {
    async function addTransportation() {
      const response = await fetch('http://localhost:8080/api/transportations', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(formData)
      });
      if (response.ok) {
        setTransportations(prev => [formData, ...prev]);
        showSnackbar('Transportation added successfully', 'success');
      } else {
        const errorData = await response.text();
        showSnackbar(errorData, 'error');
      }
    }
    addTransportation();
  };

  const handleUpdate = (id) => {
    async function updateTransportation() {
      const response = await fetch(`http://localhost:8080/api/transportations/${id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(formData)
      });
      if (response.ok) {
        setTransportations(prev => 
          prev.map(trans => 
            trans.id === id ? { ...formData, id: trans.id } : trans
          )
        );
        showSnackbar('Transportation updated successfully', 'success');
      } else {
        showSnackbar('Failed to update transportation', 'error');
      }
    }
    updateTransportation();
  };  

  const handleDelete = (id) => {
    async function deleteTransportation() {
      const response = await fetch(`http://localhost:8080/api/transportations/${id}`, {
        method: 'DELETE'
      });
      if (response.ok) {
        setTransportations(prev => prev.filter(trans => trans.id !== id));
        showSnackbar('Transportation deleted successfully', 'success');
      } else {
        showSnackbar('Failed to delete transportation', 'error');
      }
    }
    deleteTransportation();
  };

  return (
    <Box sx={{ p: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h4" component="h1">
          Transportations Management
        </Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={() => handleOpenDialog()}
        >
          Add Transportation
        </Button>
      </Box>

      <Typography variant="body1" sx={{ mb: 2, color: 'text.secondary' }}>
        Manage transportation connections between locations with operating schedules.
      </Typography>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Origin</TableCell>
              <TableCell>Destination</TableCell>
              <TableCell>Type</TableCell>
              <TableCell>Operating Days</TableCell>
              <TableCell align="center">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {transportations.map((transportation) => (
              <TableRow key={transportation.id} hover>
                <TableCell>
                  <Typography variant="body2">
                    <strong>{transportation.originLocationCode}</strong>
                  </Typography>
                </TableCell>
                <TableCell>
                  <Typography variant="body2">
                    <strong>{transportation.destinationLocationCode}</strong>
                  </Typography>
                </TableCell>
                <TableCell>
                  <Chip 
                    label={transportation.transportationType} 
                    size="small"
                    color={
                      transportation.transportationType === 'FLIGHT' ? 'primary' :
                      transportation.transportationType === 'BUS' ? 'secondary' :
                      transportation.transportationType === 'SUBWAY' ? 'info' : 'success'
                    }
                  />
                </TableCell>
                <TableCell>
                  <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                    {getDayLabels(transportation.operatingDays).map((day, index) => (
                      <Chip key={index} label={day} size="small" variant="outlined" />
                    ))}
                  </Box>
                </TableCell>
                <TableCell align="center">
                  <IconButton
                    size="small"
                    onClick={() => handleOpenDialog(transportation)}
                    color="primary"
                  >
                    <EditIcon />
                  </IconButton>
                  <IconButton
                    size="small"
                    onClick={() => handleDelete(transportation.id)}
                    color="error"
                  >
                    <DeleteIcon />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="md" fullWidth>
        <DialogTitle>
          {editingTransportation ? 'Edit Transportation' : 'Add New Transportation'}
        </DialogTitle>
        <DialogContent>
          <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2, mt: 1 }}>
            <FormControl fullWidth>
              <InputLabel>Origin Location</InputLabel>
              <Select
                name="originLocationCode"
                value={formData.originLocationCode}
                onChange={handleInputChange}
                label="Origin Location"
              >
                {locations.map((location) => (
                  <MenuItem key={location.locationCode} value={location.locationCode}>
                    {location.locationCode} - {location.name}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>

            <FormControl fullWidth>
              <InputLabel>Destination Location</InputLabel>
              <Select
                name="destinationLocationCode"
                value={formData.destinationLocationCode}
                onChange={handleInputChange}
                label="Destination Location"
              >
                {locations.map((location) => (
                  <MenuItem key={location.locationCode} value={location.locationCode}>
                    {location.locationCode} - {location.name}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>

            <FormControl fullWidth>
              <InputLabel>Transportation Type</InputLabel>
              <Select
                name="transportationType"
                value={formData.transportationType}
                onChange={handleInputChange}
                label="Transportation Type"
              >
                {transportationTypes.map((type) => (
                  <MenuItem key={type} value={type}>
                    {type}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>

            <Box>
              <Typography variant="subtitle2" sx={{ mb: 1 }}>
                Operating Days
              </Typography>
              <FormGroup sx={{ display: 'flex', flexDirection: 'row', flexWrap: 'wrap' }}>
                <FormControlLabel
                  control={
                    <Checkbox
                      checked={formData.operatingDays.length === 7}
                      onChange={handleAllDaysChange}
                    />
                  }
                  label="All Days"
                  sx={{ minWidth: '120px' }}
                />
                {daysOfWeek.map((day) => (
                  <FormControlLabel
                    key={day.value}
                    control={
                      <Checkbox
                        checked={formData.operatingDays.includes(day.value)}
                        onChange={() => handleDayChange(day.value)}
                      />
                    }
                    label={day.label}
                    sx={{ minWidth: '120px' }}
                  />
                ))}
              </FormGroup>
            </Box>
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseDialog}>Cancel</Button>
          <Button onClick={handleSubmit} variant="contained">
            {editingTransportation ? 'Update' : 'Add'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default TransportationsPage;
