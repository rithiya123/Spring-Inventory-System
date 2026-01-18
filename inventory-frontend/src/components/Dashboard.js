import React from 'react';
import { useAuth } from '../contexts/AuthContext';
import {
    Container,
    Grid,
    Paper,
    Typography,
    Card,
    CardContent,
    CardActions,
    Button,
    Box,
} from '@mui/material';
import {
    Inventory as InventoryIcon,
    History as HistoryIcon,
    SettingsBackupRestore as RecoveryIcon,
    Dashboard as DashboardIcon,
} from '@mui/icons-material';
import { Link } from 'react-router-dom';

const Dashboard = () => {
    const { user } = useAuth();

    const dashboardItems = [
        {
            title: 'Inventory Management',
            description: 'Manage inventory items, view stock levels, and perform CRUD operations',
            icon: <InventoryIcon fontSize="large" />,
            path: '/inventory',
            color: '#1976d2',
        },
        {
            title: 'Recovery Logs',
            description: 'View recovery logs and monitor system recovery operations',
            icon: <HistoryIcon fontSize="large" />,
            path: '/recovery',
            color: '#2e7d32',
        },
        {
            title: 'Pending Recoveries',
            description: 'Manage and retry pending recovery operations',
            icon: <RecoveryIcon fontSize="large" />,
            path: '/recovery/pending',
            color: '#ed6c02',
        },
        {
            title: 'System Health',
            description: 'Check health status of all services',
            icon: <DashboardIcon fontSize="large" />,
            path: '/health',
            color: '#9c27b0',
        },
    ];

    return (
        <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
            <Typography variant="h4" component="h1" gutterBottom>
                Dashboard
            </Typography>
            <Typography variant="subtitle1" color="text.secondary" gutterBottom>
                Welcome, {user?.username}! You are logged in as {user?.roles?.join(', ')}
            </Typography>

            <Grid container spacing={3} sx={{ mt: 2 }}>
                {dashboardItems.map((item) => (
                    <Grid item xs={12} sm={6} md={3} key={item.title}>
                        <Card
                            sx={{
                                height: '100%',
                                display: 'flex',
                                flexDirection: 'column',
                                transition: 'transform 0.2s',
                                '&:hover': {
                                    transform: 'translateY(-4px)',
                                },
                            }}
                        >
                            <CardContent sx={{ flexGrow: 1 }}>
                                <Box sx={{ color: item.color, mb: 2 }}>
                                    {item.icon}
                                </Box>
                                <Typography variant="h6" component="h2" gutterBottom>
                                    {item.title}
                                </Typography>
                                <Typography variant="body2" color="text.secondary">
                                    {item.description}
                                </Typography>
                            </CardContent>
                            <CardActions>
                                <Button
                                    size="small"
                                    component={Link}
                                    to={item.path}
                                    sx={{ color: item.color }}
                                >
                                    Open
                                </Button>
                            </CardActions>
                        </Card>
                    </Grid>
                ))}
            </Grid>

            <Paper sx={{ p: 3, mt: 4 }}>
                <Typography variant="h6" gutterBottom>
                    System Information
                </Typography>
                <Grid container spacing={2}>
                    <Grid item xs={12} sm={6}>
                        <Typography variant="body2">
                            <strong>Auth Service:</strong> http://localhost:8081
                        </Typography>
                        <Typography variant="body2">
                            <strong>Inventory Service:</strong> http://localhost:8082
                        </Typography>
                        <Typography variant="body2">
                            <strong>Recovery Service:</strong> http://localhost:8083
                        </Typography>
                    </Grid>
                    <Grid item xs={12} sm={6}>
                        <Typography variant="body2">
                            <strong>JWT Authentication:</strong> Enabled
                        </Typography>
                        <Typography variant="body2">
                            <strong>Recovery Mechanism:</strong> Active
                        </Typography>
                        <Typography variant="body2">
                            <strong>Database:</strong> PostgreSQL
                        </Typography>
                    </Grid>
                </Grid>
            </Paper>
        </Container>
    );
};

export default Dashboard;