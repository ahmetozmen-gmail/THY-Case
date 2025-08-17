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
  IconButton,
} from '@mui/material';
import { Add as AddIcon, Edit as EditIcon, Delete as DeleteIcon } from '@mui/icons-material';
import { useSnackbar } from '../contexts/SnackbarContext';

const LocationsPage = () => {
  const [locations, setLocations] = useState([]);
  const [openDialog, setOpenDialog] = useState(false);
  const [editingLocation, setEditingLocation] = useState(null);
  const [formData, setFormData] = useState({
    locationCode: '',
    name: '',
    country: '',
    city: ''
  });
  const { showSnackbar } = useSnackbar();

  useEffect(() => {
    async function fetchLocations() {
      const response = await fetch('http://localhost:8080/api/locations');
      const data = await response.json();
      setLocations(data);
    }
    fetchLocations();
  }, []);

  const handleOpenDialog = (location = null) => {
    if (location) {
      setEditingLocation(location);
      setFormData(location);
    } else {
      setEditingLocation(null);
      setFormData({ locationCode: '', name: '', country: '', city: '' });
    }
    setOpenDialog(true);
  };

  const handleCloseDialog = () => {
    setOpenDialog(false);
    setEditingLocation(null);
    setFormData({ locationCode: '', name: '', country: '', city: '' });
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = () => {
    if (!formData.locationCode || !formData.name || !formData.country || !formData.city) {
      showSnackbar('All fields are required', 'error');
      return;
    }

    if (editingLocation) {
      handleUpdate(editingLocation.locationCode);
      return;
    }

    handleAdd();
  };

  const handleAdd = () => {
    async function addLocation() {
      const response = await fetch('http://localhost:8080/api/locations', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(formData)
      });
      if (response.ok) {
        setLocations(prev => [...prev, formData]);
        showSnackbar('Location added successfully', 'success');
        handleCloseDialog();

      } else if (response.status === 409) {
        showSnackbar('Location code already exists', 'error');
      } else {
        showSnackbar('Failed to add location', 'error');
      }
    }
    addLocation();
  };
  
  const handleUpdate = (locationCode) => {
    async function updateLocation() {
      const response = await fetch(`http://localhost:8080/api/locations/${locationCode}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(formData)
      });
      if (response.ok) {
        setLocations(prev => 
          prev.map(loc => 
            loc.locationCode === locationCode ? formData : loc
          )
        );
        showSnackbar('Location updated successfully', 'success');
        handleCloseDialog();
      } else {
        showSnackbar('Failed to update location', 'error');
      }
    }
    updateLocation();
  };

  const handleDelete = (locationCode) => {
    async function deleteLocation() {
      const response = await fetch(`http://localhost:8080/api/locations/${locationCode}`, {
        method: 'DELETE'
      });
      if (response.ok) {
        setLocations(prev => prev.filter(loc => loc.locationCode !== locationCode));
        showSnackbar('Location deleted successfully', 'success');
      } else {
        showSnackbar('Failed to delete location', 'error');
      }
    }
    deleteLocation();
  };

  return (
    <Box sx={{ p: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h4" component="h1">
          Locations Management
        </Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={() => handleOpenDialog()}
        >
          Add Location
        </Button>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Location Code</TableCell>
              <TableCell>Name</TableCell>
              <TableCell>Country</TableCell>
              <TableCell>City</TableCell>
              <TableCell align="center">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {locations.map((location) => (
              <TableRow key={location.locationCode} hover>
                <TableCell>
                  <Typography variant="body2" sx={{ fontFamily: 'monospace', fontWeight: 'bold' }}>
                    {location.locationCode}
                  </Typography>
                </TableCell>
                <TableCell>{location.name}</TableCell>
                <TableCell>{location.country}</TableCell>
                <TableCell>{location.city}</TableCell>
                <TableCell align="center">
                  <IconButton
                    size="small"
                    onClick={() => handleOpenDialog(location)}
                    color="primary"
                  >
                    <EditIcon />
                  </IconButton>
                  <IconButton
                    size="small"
                    onClick={() => handleDelete(location.locationCode)}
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

      <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="sm" fullWidth>
        <DialogTitle>
          {editingLocation ? 'Edit Location' : 'Add New Location'}
        </DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            margin="dense"
            name="locationCode"
            label="Location Code"
            type="text"
            fullWidth
            variant="outlined"
            value={formData.locationCode}
            disabled={editingLocation}
            onChange={handleInputChange}
            helperText="IATA codes for airports (IST, SAW) or custom codes (CCIST)"
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            name="name"
            label="Location Name"
            type="text"
            fullWidth
            variant="outlined"
            value={formData.name}
            onChange={handleInputChange}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            name="country"
            label="Country"
            type="text"
            fullWidth
            variant="outlined"
            value={formData.country}
            onChange={handleInputChange}
            sx={{ mb: 2 }}
          />
          <TextField
            margin="dense"
            name="city"
            label="City"
            type="text"
            fullWidth
            variant="outlined"
            value={formData.city}
            onChange={handleInputChange}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseDialog}>Cancel</Button>
          <Button onClick={handleSubmit} variant="contained">
            {editingLocation ? 'Update' : 'Add'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default LocationsPage;
