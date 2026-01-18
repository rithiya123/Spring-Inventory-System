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
    Chip,
    Typography,
    Box,
    IconButton,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    TextField,
    Alert,
    CircularProgress,
    Grid,
    Card,
    CardContent,
} from '@mui/material';
import {
    Refresh as RefreshIcon,
    PlayArrow as PlayIcon,
    History as HistoryIcon,
    Error as ErrorIcon,
    CheckCircle as CheckCircleIcon,
    Schedule as ScheduleIcon,
} from '@mui/icons-material';
import { recoveryService } from '../services/api';

const RecoveryManagement = () => {
    const [logs, setLogs] = useState([]);
    const [pendingLogs, setPendingLogs] = useState([]);
    const [failedLogs, setFailedLogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [openDialog, setOpenDialog] = useState(false);
    const [selectedLog, setSelectedLog] = useState(null);
    const [recoveryResult, setRecoveryResult] = useState(null);

    useEffect(() => {
        fetchLogs();
    }, []);

    const fetchLogs = async () => {
        try {
            setLoading(true);
            const [allLogs, pending, failed] = await Promise.all([
                recoveryService.getLogsByEntity('all'),
                recoveryService.getPendingRecoveries(),
                recoveryService.getFailedRecoveries(),
            ]);
            setLogs(allLogs.data || []);
            setPendingLogs(pending.data || []);
            setFailedLogs(failed.data || []);
        } catch (error) {
            console.error('Failed to fetch logs:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleRecover = async (logId) => {
        try {
            const response = await recoveryService.recoverOperation(logId);
            setRecoveryResult(response.data);
            fetchLogs();
            setOpenDialog(true);
        } catch (error) {
            setRecoveryResult({
                success: false,
                message: error.response?.data?.message || 'Recovery failed',
            });
            setOpenDialog(true);
        }
    };

    const getStatusColor = (status) => {
        switch (status) {
            case 'COMPLETED': return 'success';
            case 'FAILED': return 'error';
            case 'PENDING': return 'warning';
            case 'PROCESSING': return 'info';
            case 'RETRY_SCHEDULED': return 'secondary';
            default: return 'default';
        }
    };

    const getOperationColor = (operation) => {
        switch (operation) {
            case 'CREATE': return 'success';
            case 'UPDATE': return 'info';
            case 'DELETE': return 'error';
            case 'RECOVER': return 'warning';
            default: return 'default';
        }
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
                        <HistoryIcon sx={{ mr: 1, verticalAlign: 'middle' }} />
                        Recovery Management
                    </Typography>
                    <Button
                        variant="outlined"
                        startIcon={<RefreshIcon />}
                        onClick={fetchLogs}
                    >
                        Refresh
                    </Button>
                </Box>

                <Grid container spacing={3} sx={{ mb: 4 }}>
                    <Grid item xs={12} sm={6} md={3}>
                        <Card>
                            <CardContent>
                                <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                    <ScheduleIcon color="warning" sx={{ mr: 1 }} />
                                    <Typography variant="h6">
                                        Pending
                                    </Typography>
                                </Box>
                                <Typography variant="h4">
                                    {pendingLogs.length}
                                </Typography>
                            </CardContent>
                        </Card>
                    </Grid>
                    <Grid item xs={12} sm={6} md={3}>
                        <Card>
                            <CardContent>
                                <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                    <ErrorIcon color="error" sx={{ mr: 1 }} />
                                    <Typography variant="h6">
                                        Failed
                                    </Typography>
                                </Box>
                                <Typography variant="h4">
                                    {failedLogs.length}
                                </Typography>
                            </CardContent>
                        </Card>
                    </Grid>
                    <Grid item xs={12} sm={6} md={3}>
                        <Card>
                            <CardContent>
                                <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                    <CheckCircleIcon color="success" sx={{ mr: 1 }} />
                                    <Typography variant="h6">
                                        Completed
                                    </Typography>
                                </Box>
                                <Typography variant="h4">
                                    {logs.filter(log => log.status === 'COMPLETED').length}
                                </Typography>
                            </CardContent>
                        </Card>
                    </Grid>
                    <Grid item xs={12} sm={6} md={3}>
                        <Card>
                            <CardContent>
                                <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                                    <HistoryIcon color="info" sx={{ mr: 1 }} />
                                    <Typography variant="h6">
                                        Total Logs
                                    </Typography>
                                </Box>
                                <Typography variant="h4">
                                    {logs.length}
                                </Typography>
                            </CardContent>
                        </Card>
                    </Grid>
                </Grid>

                {/* Pending Recoveries */}
                {pendingLogs.length > 0 && (
                    <Paper sx={{ p: 3, mb: 4 }}>
                        <Typography variant="h6" gutterBottom>
                            Pending Recoveries
                        </Typography>
                        <TableContainer>
                            <Table size="small">
                                <TableHead>
                                    <TableRow>
                                        <TableCell>ID</TableCell>
                                        <TableCell>Operation</TableCell>
                                        <TableCell>Entity</TableCell>
                                        <TableCell>Recovery Token</TableCell>
                                        <TableCell>Performed By</TableCell>
                                        <TableCell>Retry Count</TableCell>
                                        <TableCell>Actions</TableCell>
                                    </TableRow>
                                </TableHead>
                                <TableBody>
                                    {pendingLogs.map((log) => (
                                        <TableRow key={log.id}>
                                            <TableCell>{log.id}</TableCell>
                                            <TableCell>
                                                <Chip
                                                    label={log.operationType}
                                                    size="small"
                                                    color={getOperationColor(log.operationType)}
                                                />
                                            </TableCell>
                                            <TableCell>{log.entityId}</TableCell>
                                            <TableCell>
                                                <Typography variant="caption">
                                                    {log.recoveryToken.substring(0, 16)}...
                                                </Typography>
                                            </TableCell>
                                            <TableCell>{log.performedBy}</TableCell>
                                            <TableCell>{log.retryCount}</TableCell>
                                            <TableCell>
                                                <Button
                                                    size="small"
                                                    startIcon={<PlayIcon />}
                                                    onClick={() => handleRecover(log.id)}
                                                >
                                                    Recover
                                                </Button>
                                            </TableCell>
                                        </TableRow>
                                    ))}
                                </TableBody>
                            </Table>
                        </TableContainer>
                    </Paper>
                )}

                {/* All Recovery Logs */}
                <Paper sx={{ p: 3 }}>
                    <Typography variant="h6" gutterBottom>
                        All Recovery Logs
                    </Typography>
                    <TableContainer sx={{ maxHeight: 500 }}>
                        <Table stickyHeader size="small">
                            <TableHead>
                                <TableRow>
                                    <TableCell>ID</TableCell>
                                    <TableCell>Timestamp</TableCell>
                                    <TableCell>Operation</TableCell>
                                    <TableCell>Entity</TableCell>
                                    <TableCell>Status</TableCell>
                                    <TableCell>Performed By</TableCell>
                                    <TableCell>Recovery Token</TableCell>
                                    <TableCell>Actions</TableCell>
                                </TableRow>
                            </TableHead>
                            <TableBody>
                                {logs.map((log) => (
                                    <TableRow key={log.id}>
                                        <TableCell>{log.id}</TableCell>
                                        <TableCell>
                                            {new Date(log.timestamp).toLocaleString()}
                                        </TableCell>
                                        <TableCell>
                                            <Chip
                                                label={log.operationType}
                                                size="small"
                                                color={getOperationColor(log.operationType)}
                                            />
                                        </TableCell>
                                        <TableCell>{log.entityId}</TableCell>
                                        <TableCell>
                                            <Chip
                                                label={log.status}
                                                size="small"
                                                color={getStatusColor(log.status)}
                                            />
                                        </TableCell>
                                        <TableCell>{log.performedBy}</TableCell>
                                        <TableCell>
                                            <Typography variant="caption">
                                                {log.recoveryToken.substring(0, 16)}...
                                            </Typography>
                                        </TableCell>
                                        <TableCell>
                                            {log.status === 'FAILED' && log.retryCount < 3 && (
                                                <Button
                                                    size="small"
                                                    startIcon={<PlayIcon />}
                                                    onClick={() => handleRecover(log.id)}
                                                >
                                                    Retry
                                                </Button>
                                            )}
                                        </TableCell>
                                    </TableRow>
                                ))}
                            </TableBody>
                        </Table>
                    </TableContainer>
                </Paper>
            </Box>

            {/* Recovery Result Dialog */}
            <Dialog open={openDialog} onClose={() => setOpenDialog(false)}>
                <DialogTitle>Recovery Result</DialogTitle>
                <DialogContent>
                    {recoveryResult && (
                        <Alert
                            severity={recoveryResult.success ? "success" : "error"}
                            sx={{ mt: 2 }}
                        >
                            {recoveryResult.message}
                        </Alert>
                    )}
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setOpenDialog(false)}>Close</Button>
                </DialogActions>
            </Dialog>
        </Container>
    );
};

export default RecoveryManagement;