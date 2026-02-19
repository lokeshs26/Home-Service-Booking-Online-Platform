import React, { useState, useEffect, useContext } from 'react';
import axios from 'axios';
import { ProviderContext } from '../context/ProviderContext';

const ActiveJob = () => {
    const { url, token } = useContext(ProviderContext);
    const [myJobs, setMyJobs] = useState([]);
    const [otp, setOtp] = useState("");
    const [loading, setLoading] = useState(true);

    const fetchMyJobs = async () => {
        if (!token) return;
        setLoading(true);
        try {
            const response = await axios.get(`${url}/api/provider/my-jobs`, {
                headers: { Authorization: `Bearer ${token}` }
            });
            setMyJobs(response.data);
        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchMyJobs();
    }, [token]);

    const verifyOtp = async (orderId) => {
        try {
            const response = await axios.post(`${url}/api/provider/verify-otp`, { orderId, otp }, {
                headers: { Authorization: `Bearer ${token}` }
            });
            if (response.data) {
                alert("OTP Verified! Service has officially started.");
                fetchMyJobs();
            }
        } catch (error) {
            alert(error.response?.data?.message || "Invalid OTP. Please ask the customer for the 4-digit code.");
        }
    };

    const updateStatus = async (orderId, status) => {
        try {
            const response = await axios.post(`${url}/api/provider/update-status`, { orderId, status }, {
                headers: { Authorization: `Bearer ${token}` }
            });
            if (response.data) {
                alert(`Status updated to: ${status}`);
                fetchMyJobs();
            }
        } catch (error) {
            alert("Failed to update status");
        }
    };

    const activeJobs = myJobs.filter(j => j.trackingStatus !== 'Completed');

    return (
        <div style={{ animation: 'fadeIn 0.5s' }}>
            <div style={header}>
                <h1>My Active Jobs</h1>
                <p>Manage your ongoing services and update their status in real-time.</p>
            </div>

            {loading ? (
                <div style={{ textAlign: 'center', padding: '50px' }}>Loading your jobs...</div>
            ) : activeJobs.length === 0 ? (
                <div style={emptyState}>
                    <div style={{ fontSize: '50px' }}>🏙️</div>
                    <h3>No active jobs</h3>
                    <p>When you accept a job request, it will appear here for management.</p>
                </div>
            ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '30px', marginTop: '30px' }}>
                    {activeJobs.map((job) => (
                        <div key={job.id} style={jobCard}>
                            <div style={cardTop}>
                                <div>
                                    <div style={statusBadge(job.trackingStatus)}>{job.trackingStatus.replace('_', ' ')}</div>
                                    <h2 style={{ marginTop: '10px', color: '#1a237e' }}>Order #{job.orderId}</h2>
                                </div>
                                <div style={{ textAlign: 'right' }}>
                                    <div style={{ fontSize: '24px', fontWeight: '800', color: '#1a237e' }}>₹{job.amount}</div>
                                    <div style={{ fontSize: '14px', color: '#666' }}>{job.serviceDate}</div>
                                </div>
                            </div>

                            <hr style={divider} />

                            <div style={cardContent}>
                                <div style={customerInfoSelectors}>
                                    <h3 style={sectionTitle}>Customer Details</h3>
                                    <div style={infoItem}>
                                        <span style={label}>Person:</span>
                                        <span style={value}>{job.firstName} {job.lastName}</span>
                                    </div>
                                    <div style={infoItem}>
                                        <span style={label}>Call:</span>
                                        <span style={value}><a href={`tel:${job.phone}`} style={{ color: '#1a237e', textDecoration: 'underline' }}>{job.phone}</a></span>
                                    </div>
                                    <div style={infoItem}>
                                        <span style={label}>Address:</span>
                                        <span style={value}>{job.street}, {job.city}, {job.state} - {job.pincode}</span>
                                    </div>
                                </div>

                                <div style={actionSection}>
                                    <h3 style={sectionTitle}>Service Control</h3>
                                    {job.trackingStatus === 'Confirmed' || job.trackingStatus === 'Out for Service' ? (
                                        <div style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
                                            <div style={otpBox}>
                                                <p style={{ fontSize: '13px', marginBottom: '8px', color: '#666' }}>
                                                    Enter Customer OTP (visible in their My Orders & Email):
                                                </p>
                                                <div style={{ display: 'flex', gap: '10px' }}>
                                                    <input
                                                        type="text"
                                                        placeholder="4-digit OTP"
                                                        maxLength="4"
                                                        value={otp}
                                                        onChange={(e) => setOtp(e.target.value)}
                                                        style={otpInput}
                                                    />
                                                    <button onClick={() => verifyOtp(job.id)} style={startBtn}>Verify & Start</button>
                                                </div>
                                            </div>
                                            <button
                                                onClick={() => updateStatus(job.id, 'Out for Service')}
                                                style={transitBtn}
                                                disabled={job.trackingStatus === 'Out for Service'}
                                            >
                                                {job.trackingStatus === 'Out for Service' ? '🚚 In Transit' : 'Mark Out for Service'}
                                            </button>
                                        </div>
                                    ) : job.trackingStatus === 'Service Started' ? (
                                        <div style={ongoingMsg}>
                                            <p>Service is currently in progress. Ensure patient safety and quality of work.</p>
                                            <button onClick={() => updateStatus(job.id, 'Completed')} style={completeBtn}>Complete Job & End Service</button>
                                        </div>
                                    ) : null}
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

const header = {
    marginBottom: '30px'
};

const jobCard = {
    padding: '30px',
    backgroundColor: '#fff',
    borderRadius: '20px',
    boxShadow: '0 10px 25px rgba(0,0,0,0.05)',
    border: '1px solid #f0f0f0',
    overflow: 'hidden'
};

const cardTop = {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start'
};

const statusBadge = (status) => ({
    display: 'inline-block',
    padding: '6px 15px',
    borderRadius: '20px',
    fontSize: '12px',
    fontWeight: '700',
    textTransform: 'uppercase',
    letterSpacing: '0.5px',
    backgroundColor: status === 'Confirmed' ? '#eff6ff' : status === 'Service Started' ? '#f0fdf4' : '#fff7ed',
    color: status === 'Confirmed' ? '#1a237e' : status === 'Service Started' ? '#15803d' : '#c2410c',
    border: `1px solid ${status === 'Confirmed' ? '#1a237e20' : status === 'Service Started' ? '#15803d20' : '#c2410c20'}`
});

const divider = {
    margin: '25px 0',
    border: 'none',
    borderTop: '1px solid #eee'
};

const cardContent = {
    display: 'grid',
    gridTemplateColumns: 'minmax(300px, 1fr) 1.2fr',
    gap: '40px'
};

const sectionTitle = {
    fontSize: '16px',
    color: '#9ca3af',
    textTransform: 'uppercase',
    letterSpacing: '1px',
    marginBottom: '15px'
};

const infoItem = {
    display: 'flex',
    marginBottom: '10px',
    fontSize: '15px'
};

const label = {
    width: '80px',
    color: '#6b7280',
    fontWeight: '500'
};

const value = {
    flex: 1,
    color: '#111827',
    fontWeight: '600'
};

const otpBox = {
    backgroundColor: '#f8fafc',
    padding: '20px',
    borderRadius: '12px',
    border: '1px dashed #cbd5e1'
};

const otpInput = {
    flex: 1,
    padding: '12px',
    borderRadius: '8px',
    border: '1.5px solid #e2e8f0',
    fontSize: '18px',
    fontWeight: 'bold',
    textAlign: 'center',
    letterSpacing: '5px'
};

const startBtn = {
    padding: '12px 25px',
    backgroundColor: '#1a237e',
    color: 'white',
    border: 'none',
    borderRadius: '8px',
    cursor: 'pointer',
    fontWeight: 'bold'
};

const transitBtn = {
    padding: '12px',
    backgroundColor: '#f1f5f9',
    color: '#475569',
    border: '1px solid #e2e8f0',
    borderRadius: '8px',
    cursor: 'pointer',
    fontWeight: '600'
};

const completeBtn = {
    width: '100%',
    padding: '15px',
    backgroundColor: '#15803d',
    color: 'white',
    border: 'none',
    borderRadius: '10px',
    cursor: 'pointer',
    fontWeight: 'bold',
    fontSize: '16px',
    marginTop: '10px',
    boxShadow: '0 4px 12px rgba(21, 128, 61, 0.2)'
};

const ongoingMsg = {
    padding: '20px',
    backgroundColor: '#f0fdf4',
    borderRadius: '12px',
    color: '#166534',
    fontSize: '14px',
    lineHeight: '1.5'
};

const emptyState = {
    textAlign: 'center',
    padding: '100px 20px',
    backgroundColor: 'white',
    borderRadius: '20px',
    boxShadow: '0 4px 12px rgba(0,0,0,0.05)',
    marginTop: '20px'
};

const customerInfoSelectors = {
    display: 'flex',
    flexDirection: 'column'
};

const actionSection = {
    display: 'flex',
    flexDirection: 'column'
};

export default ActiveJob;
