import React, { useState, useEffect } from 'react';
import {
    Container,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Button,
    IconButton,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    TextField,
    Snackbar,
    Alert,
    Box,
    Typography,
    Chip,
    Tooltip,
    CircularProgress,
} from '@mui/material';
import {
    Add as AddIcon,
    Edit as EditIcon,
    Delete as DeleteIcon,
    Restore as RestoreIcon,
    History as HistoryIcon,
    Inventory as InventoryIcon,
} from '@mui/icons-material';
import { inventoryService, recoveryService } from '../services/api';
import { useAuth } from '../contexts/AuthContext';

const InventoryManagement = () => {
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [openDialog, setOpenDialog] = useState(false);
    const [openRecoveryDialog, setOpenRecoveryDialog] = useState(false);
    const [selectedItem, setSelectedItem] = useState(null);
    const [formData, setFormData] = useState({
        name: '',
        sku: '',
        description: '',
        quantity: 0,
        price: 0,
        category: '',
    });
    const [recoveryLogs, setRecoveryLogs] = useState([]);
    const [snackbar, setSnackbar] = useState({
        open: false,
        message: '',
        severity: 'success',
    });
    const { user } = useAuth();

    useEffect(() => {
        fetchItems();
    }, []);

    const fetchItems = async () => {
        try {
            setLoading(true);
            const response = await inventoryService.getAllItems();
            setItems(response.data);
        } catch (error) {
            showSnackbar('Failed to fetch items', 'error');
        } finally {
            setLoading(false);
        }
    };

    const handleCreateOrUpdate = async () => {
        try {
            if (selectedItem) {
                await inventoryService.updateItem(selectedItem.id, formData);
                showSnackbar('Item updated successfully', 'success');
            } else {
                await inventoryService.createItem(formData);
                showSnackbar('Item created successfully', 'success');
            }
            fetchItems();
            setOpenDialog(false);
            resetForm();
        } catch (error) {
            showSnackbar(error.response?.data?.message || 'Operation failed', 'error');
        }
    };

    const handleDelete = async (id) => {
        if (window.confirm('Are you sure you want to delete this item?')) {
            try {
                await inventoryService.deleteItem(id);
                showSnackbar('Item deleted successfully', 'success');
                fetchItems();
            } catch (error) {
                showSnackbar('Deletion failed', 'error');
            }
        }
    };

    const handleRecover = async (recoveryToken) => {
        try {
            await inventoryService.recoverItem(recoveryToken);
            showSnackbar('Item recovered successfully', 'success');
            fetchItems();
        } catch (error) {
            showSnackbar('Recovery failed', 'error');
        }
    };

    const viewRecoveryLogs = async (item) => {
        try {
            const response = await recoveryService.getLogsByEntity(item.id.toString());
            setRecoveryLogs(response.data);
            setSelectedItem(item);
            setOpenRecoveryDialog(true);
        } catch (error) {
            showSnackbar('Failed to fetch recovery logs', 'error');
        }
    };

    const updateQuantity = async (id, change) => {
        try {
            await inventoryService.updateQuantity(id, change);
            showSnackbar(`Quantity updated by ${change > 0 ? '+' : ''}${change}`, 'success');
            fetchItems();
        } catch (error) {
            showSnackbar('Quantity update failed', 'error');
        }
    };

    const showSnackbar = (message, severity) => {
        setSnackbar({ open: true, message, severity });
    };

    const resetForm = () => {
        setFormData({
            name: '',
            sku: '',
            description: '',
            quantity: 0,
            price: 0,
            category: '',
        });
        setSelectedItem(null);
    };

    const handleEdit = (item) => {
        setSelectedItem(item);
        setFormData({
            name: item.name,
            sku: item.sku,
            description: item.description || '',
            quantity: item.quantity,
            price: item.price,
            category: item.category || '',
        });
        setOpenDialog(true);
    };

    if (loading) {
        return (
            <Container sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
                <CircularProgress />
            </Container>
        );
    }

    return (
        <Container maxWidth="xl">
            <Box sx={{ my: 4 }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
                    <Typography variant="h4" component="h1">
                        <InventoryIcon sx={{ mr: 1, verticalAlign: 'middle' }} />
                        Inventory Management
                    </Typography>
                    {user?.roles?.includes('ROLE_ADMIN') && (
                        <Button
                            variant="contained"
                            startIcon={<AddIcon />}
                            onClick={() => {
                                resetForm();
                                setOpenDialog(true);
                            }}
                        >
                            Add New Item
                        </Button>
                    )}
                </Box>

                <TableContainer component={Paper}>
                    <Table>
                        <TableHead>
                            <TableRow>
                                <TableCell>Name</TableCell>
                                <TableCell>SKU</TableCell>
                                <TableCell>Description</TableCell>
                                <TableCell>Quantity</TableCell>
                                <TableCell>Price</TableCell>
                                <TableCell>Category</TableCell>
                                <TableCell>Status</TableCell>
                                <TableCell>Recovery Token</TableCell>
                                <TableCell>Actions</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {items.map((item) => (
                                <TableRow key={item.id}>
                                    <TableCell>{item.name}</TableCell>
                                    <TableCell>
                                        <Chip label={item.sku} size="small" />
                                    </TableCell>
                                    <TableCell>
                                        <Typography variant="body2" noWrap sx={{ maxWidth: 200 }}>
                                            {item.description || '-'}
                                        </Typography>
                                    </TableCell>
                                    <TableCell>
                                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                            {item.quantity}
                                            {user?.roles?.includes('ROLE_ADMIN') && (
                                                <>
                                                    <Button
                                                        size="small"
                                                        variant="outlined"
                                                        onClick={() => updateQuantity(item.id, 1)}
                                                    >
                                                        +1
                                                    </Button>
                                                    <Button
                                                        size="small"
                                                        variant="outlined"
                                                        onClick={() => updateQuantity(item.id, -1)}
                                                        disabled={item.quantity <= 0}
                                                    >
                                                        -1
                                                    </Button>
                                                </>
                                            )}
                                        </Box>
                                    </TableCell>
                                    <TableCell>${item.price.toFixed(2)}</TableCell>
                                    <TableCell>
                                        {item.category && (
                                            <Chip label={item.category} size="small" variant="outlined" />
                                        )}
                                    </TableCell>
                                    <TableCell>
                                        {item.isDeleted ? (
                                            <Chip label="Deleted" color="error" size="small" />
                                        ) : (
                                            <Chip label="Active" color="success" size="small" />
                                        )}
                                    </TableCell>
                                    <TableCell>
                                        <Tooltip title={item.recoveryToken}>
                                            <Typography variant="caption" noWrap sx={{ maxWidth: 100, display: 'block' }}>
                                                {item.recoveryToken.substring(0, 8)}...
                                            </Typography>
                                        </Tooltip>
                                    </TableCell>
                                    <TableCell>
                                        {user?.roles?.includes('ROLE_ADMIN') && (
                                            <>
                                                <Tooltip title="Edit">
                                                    <IconButton onClick={() => handleEdit(item)}>
                                                        <EditIcon />
                                                    </IconButton>
                                                </Tooltip>
                                                <Tooltip title="Delete">
                                                    <IconButton onClick={() => handleDelete(item.id)}>
                                                        <DeleteIcon />
                                                    </IconButton>
                                                </Tooltip>
                                                {item.isDeleted && (
                                                    <Tooltip title="Recover">
                                                        <IconButton onClick={() => handleRecover(item.recoveryToken)}>
                                                            <RestoreIcon />
                                                        </IconButton>
                                                    </Tooltip>
                                                )}
                                            </>
                                        )}
                                        <Tooltip title="View Recovery Logs">
                                            <IconButton onClick={() => viewRecoveryLogs(item)}>
                                                <HistoryIcon />
                                            </IconButton>
                                        </Tooltip>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </TableContainer>
            </Box>

            {/* Create/Edit Dialog */}
            <Dialog open={openDialog} onClose={() => setOpenDialog(false)} maxWidth="sm" fullWidth>
                <DialogTitle>
                    {selectedItem ? 'Edit Inventory Item' : 'Create New Inventory Item'}
                </DialogTitle>
                <DialogContent>
                    <TextField
                        fullWidth
                        label="Name"
                        value={formData.name}
                        onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                        margin="normal"
                        required
                    />
                    <TextField
                        fullWidth
                        label="SKU"
                        value={formData.sku}
                        onChange={(e) => setFormData({ ...formData, sku: e.target.value })}
                        margin="normal"
                        required
                        disabled={!!selectedItem}
                    />
                    <TextField
                        fullWidth
                        label="Description"
                        value={formData.description}
                        onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                        margin="normal"
                        multiline
                        rows={3}
                    />
                    <TextField
                        fullWidth
                        label="Quantity"
                        type="number"
                        value={formData.quantity}
                        onChange={(e) => setFormData({ ...formData, quantity: parseInt(e.target.value) || 0 })}
                        margin="normal"
                        required
                        inputProps={{ min: 0 }}
                    />
                    <TextField
                        fullWidth
                        label="Price"
                        type="number"
                        value={formData.price}
                        onChange={(e) => setFormData({ ...formData, price: parseFloat(e.target.value) || 0 })}
                        margin="normal"
                        required
                        inputProps={{ step: 0.01, min: 0 }}
                    />
                    <TextField
                        fullWidth
                        label="Category"
                        value={formData.category}
                        onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                        margin="normal"
                    />
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setOpenDialog(false)}>Cancel</Button>
                    <Button onClick={handleCreateOrUpdate} variant="contained">
                        {selectedItem ? 'Update' : 'Create'}
                    </Button>
                </DialogActions>
            </Dialog>

            {/* Recovery Logs Dialog */}
            <Dialog
                open={openRecoveryDialog}
                onClose={() => setOpenRecoveryDialog(false)}
                maxWidth="md"
                fullWidth
            >
                <DialogTitle>
                    Recovery Logs for {selectedItem?.name} (SKU: {selectedItem?.sku})
                </DialogTitle>
                <DialogContent>
                    <TableContainer component={Paper} sx={{ maxHeight: 400 }}>
                        <Table stickyHeader size="small">
                            <TableHead>
                                <TableRow>
                                    <TableCell>Operation</TableCell>
                                    <TableCell>Timestamp</TableCell>
                                    <TableCell>User</TableCell>
                                    <TableCell>Status</TableCell>
                                    <TableCell>Retry Count</TableCell>
                                    <TableCell>Recovery Token</TableCell>
                                </TableRow>
                            </TableHead>
                            <TableBody>
                                {recoveryLogs.map((log) => (
                                    <TableRow key={log.id}>
                                        <TableCell>
                                            <Chip
                                                label={log.operationType}
                                                size="small"
                                                color={
                                                    log.operationType === 'CREATE' ? 'success' :
                                                        log.operationType === 'UPDATE' ? 'info' :
                                                            log.operationType === 'DELETE' ? 'error' :
                                                                'warning'
                                                }
                                            />
                                        </TableCell>
                                        <TableCell>
                                            {new Date(log.timestamp).toLocaleString()}
                                        </TableCell>
                                        <TableCell>{log.performedBy}</TableCell>
                                        <TableCell>
                                            <Chip
                                                label={log.status}
                                                size="small"
                                                color={
                                                    log.status === 'COMPLETED' ? 'success' :
                                                        log.status === 'FAILED' ? 'error' :
                                                            log.status === 'PENDING' ? 'warning' :
                                                                'default'
                                                }
                                            />
                                        </TableCell>
                                        <TableCell>{log.retryCount}</TableCell>
                                        <TableCell>
                                            <Typography variant="caption">
                                                {log.recoveryToken.substring(0, 16)}...
                                            </Typography>
                                        </TableCell>
                                    </TableRow>
                                ))}
                            </TableBody>
                        </Table>
                    </TableContainer>
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setOpenRecoveryDialog(false)}>Close</Button>
                </DialogActions>
            </Dialog>

            <Snackbar
                open={snackbar.open}
                autoHideDuration={6000}
                onClose={() => setSnackbar({ ...snackbar, open: false })}
            >
                <Alert severity={snackbar.severity}>
                    {snackbar.message}
                </Alert>
            </Snackbar>
        </Container>
    );
};

export default InventoryManagement;