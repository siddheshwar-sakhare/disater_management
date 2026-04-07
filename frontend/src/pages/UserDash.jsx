import React, { useState, useEffect } from 'react';
import axios from 'axios';

const UserDash = () => {
  const [incidents, setIncidents] = useState([]);
  const [resources, setResources] = useState([]);
  const [volunteers, setVolunteers] = useState([]);
  const [reqResources, setReqResources] = useState([]);
  const [shelters, setShelters] = useState([]);
  
  const [showReportForm, setShowReportForm] = useState(false);
  const [reportData, setReportData] = useState({ name: '', description: '', latitude: '', longitude: '' });
  
  const [showReqForm, setShowReqForm] = useState(false);
  const [reqData, setReqData] = useState({ type: '', quantity: '' });
  
  const [showVolForm, setShowVolForm] = useState(false);
  const [volData, setVolData] = useState({ name: '', contact: '', skill: '' });
  
  // Tab State
  const [activeTab, setActiveTab] = useState('incidents');

  useEffect(() => {
    loadAllData();
  }, [activeTab]); // Refresh when tabs switch too!

  const loadAllData = () => {
    loadIncidents();
    loadResources();
    loadVolunteers();
    loadReqResources();
    loadShelters();
  };

  const loadIncidents = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/disaster-reports');
      setIncidents(res.data);
    } catch (err) { console.error('Error loading incidents', err); }
  };

  const loadResources = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/resources');
      if (Array.isArray(res.data)) setResources(res.data);
    } catch (err) { console.error('Error loading resources', err); }
  };

  const loadVolunteers = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/volunteers');
      setVolunteers(res.data);
    } catch (err) { console.error('Error loading volunteers', err); }
  };

  const loadReqResources = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/req-res');
      setReqResources(res.data);
    } catch (err) { console.error('Error loading requested resources', err); }
  };

  const loadShelters = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/shelters');
      setShelters(res.data);
    } catch (err) { console.error('Error loading shelters', err); }
  };

  // --- VOLUNTEER ACTIONS ---
  const toggleVolunteerStatus = async (vol) => {
    try {
      // Toggle string logic
      const newStatus = vol.status.toLowerCase() === 'available' ? 'Busy' : 'Available';
      
      // Update uses ModelAttribute on backend, requires FormData
      const formData = new FormData();
      formData.append('id', vol.id);
      formData.append('name', vol.name);
      formData.append('contact', vol.contact);
      formData.append('skill', vol.skill);
      formData.append('status', newStatus);

      await axios.put(`http://localhost:7000/api/volunteers/${vol.id}`, formData);
      loadVolunteers(); // Refresh UI perfectly
    } catch (err) {
      alert('Failed to update volunteer status!');
      console.error(err);
    }
  };

  const registerVolunteer = async (e) => {
    e.preventDefault();
    if (!volData.name || !volData.contact || !volData.skill) return alert("Please fill all fields.");
    try {
      const formData = new FormData();
      formData.append('name', volData.name);
      formData.append('contact', volData.contact);
      formData.append('skill', volData.skill);
      formData.append('status', 'Available');

      await axios.post('http://localhost:7000/api/volunteers', formData);
      alert('You have successfully registered as a Field Operative! Check the Volunteer Panel.');
      setVolData({ name: '', contact: '', skill: '' });
      setShowVolForm(false);
      loadVolunteers();
    } catch (err) {
      alert('Network Error during registration.');
      console.error(err);
    }
  };

  // --- RESOURCE ACTIONS ---
  const submitResourceRequest = async (e) => {
    e.preventDefault();
    if (!reqData.type || !reqData.quantity) return alert("Fill all fields");
    try {
      await axios.post('http://localhost:7000/api/req-res', {
        type: reqData.type,
        quantity: parseInt(reqData.quantity)
      });
      alert('Supply Request Submitted to Logistics!');
      setReqData({ type: '', quantity: '' });
      setShowReqForm(false);
      loadReqResources();
    } catch (err) {
      alert('Failed to submit resource request.');
      console.error(err);
    }
  };

  // --- INCIDENT ACTIONS ---
  const getLocation = () => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => setReportData({ ...reportData, latitude: pos.coords.latitude, longitude: pos.coords.longitude }),
        (err) => alert('Geolocation error: ' + err.message)
      );
    } else {
      alert('Geolocation not supported by this browser.');
    }
  };

  const submitReport = async (e) => {
    e.preventDefault();
    if (!reportData.name || !reportData.description || !reportData.latitude || !reportData.longitude) {
      alert('Please fill out all fields and collect GPS location.');
      return;
    }
    try {
      const payload = {
        incidentTitle: reportData.name,
        category: 'NATURAL_DISASTER',
        priority: 'CRITICAL',
        description: reportData.description,
        location: `GPS: ${reportData.latitude}, ${reportData.longitude}`,
        latitude: reportData.latitude,
        longitude: reportData.longitude,
        incidentDateTime: new Date().toISOString().split('Z')[0],
        reporterName: 'Citizen User',
        reporterContact: 'N/A'
      };
      await axios.post('http://localhost:7000/api/disaster-reports', payload);
      alert('Emergency successfully reported!');
      setReportData({ name: '', description: '', latitude: '', longitude: '' });
      setShowReportForm(false);
      loadIncidents();
    } catch (err) {
      alert('Error submitting report. Please check server logs.');
    }
  };

  return (
    <div className="flex min-h-screen bg-gray-50 text-gray-900 font-sans">
      
      {/* Sidebar Navigation */}
      <nav className="w-72 bg-white border-r border-gray-200 flex flex-col shadow-sm">
        <div className="p-6 border-b border-gray-100">
           <h1 className="text-xl font-bold tracking-tight text-blue-700">DisasterRelief<span className="text-gray-900">Hub</span></h1>
           <p className="text-xs text-gray-500 mt-1">Interactive Command v2.0</p>
        </div>
        
        <div className="p-4 flex-1 space-y-2">
          <button onClick={() => setActiveTab('incidents')} className={`w-full flex justify-between items-center px-4 py-3 text-sm font-medium rounded-lg transition-colors ${activeTab === 'incidents' ? 'bg-blue-50 text-blue-700 shadow-sm' : 'text-gray-600 hover:bg-gray-100'}`}>
            <span>Active Incidents</span>
            <span className="bg-white border text-gray-500 rounded-full px-2 py-0.5 text-xs font-bold">{incidents.length}</span>
          </button>
          
          <button onClick={() => setActiveTab('resources')} className={`w-full flex justify-between items-center px-4 py-3 text-sm font-medium rounded-lg transition-colors ${activeTab === 'resources' ? 'bg-blue-50 text-blue-700 shadow-sm' : 'text-gray-600 hover:bg-gray-100'}`}>
            <span>Logistics & Supply</span>
            <span className="bg-white border text-gray-500 rounded-full px-2 py-0.5 text-xs font-bold">{resources.length + reqResources.length}</span>
          </button>

          <button onClick={() => setActiveTab('volunteers')} className={`w-full flex justify-between items-center px-4 py-3 text-sm font-medium rounded-lg transition-colors ${activeTab === 'volunteers' ? 'bg-blue-50 text-blue-700 shadow-sm' : 'text-gray-600 hover:bg-gray-100'}`}>
            <span>Personnel Roster</span>
            <span className="bg-white border text-gray-500 rounded-full px-2 py-0.5 text-xs font-bold">{volunteers.length}</span>
          </button>

          <button onClick={() => setActiveTab('shelters')} className={`w-full flex justify-between items-center px-4 py-3 text-sm font-medium rounded-lg transition-colors ${activeTab === 'shelters' ? 'bg-indigo-50 text-indigo-700 shadow-sm' : 'text-gray-600 hover:bg-gray-100'}`}>
            <span>Safe Shelters</span>
            <span className="bg-white border text-gray-500 rounded-full px-2 py-0.5 text-xs font-bold">{shelters.length}</span>
          </button>
        </div>

        <div className="p-4 bg-gray-50 space-y-2">
           <button onClick={() => setShowVolForm(true)} className="w-full bg-slate-800 hover:bg-slate-900 text-white px-4 py-2 text-sm font-bold rounded-lg shadow-sm transition-all focus:ring-2 focus:ring-slate-500 focus:outline-none">
             🤝 Join Response Team
           </button>
           <button onClick={() => setShowReportForm(true)} className="w-full bg-red-600 hover:bg-red-700 text-white px-4 py-3 text-sm font-bold rounded-lg shadow-md transition-all hover:shadow-lg focus:ring-2 focus:ring-red-500 focus:outline-none">
             🚨 Report Emergency
           </button>
        </div>
      </nav>

      {/* Main Content Area */}
      <main className="flex-1 overflow-y-auto">
        <header className="bg-white border-b border-gray-200 px-8 py-6 flex flex-col md:flex-row justify-between items-start md:items-center shadow-sm">
           <div>
             <h2 className="text-3xl font-black text-gray-900 tracking-tight">
                {activeTab === 'incidents' && 'Live Incident Board'}
                {activeTab === 'resources' && 'Supply Chain Command'}
                {activeTab === 'volunteers' && 'Field Personnel Manager'}
                {activeTab === 'shelters' && 'Emergency Shelters'}
             </h2>
             <p className="text-gray-500 mt-1 text-sm">Monitor and interact with real-time backend data.</p>
           </div>
           
           <div className="flex items-center space-x-3 mt-4 md:mt-0 bg-gray-50 px-4 py-2 border rounded-full">
              <span className="flex h-3 w-3 relative">
                <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-green-400 opacity-75"></span>
                <span className="relative inline-flex rounded-full h-3 w-3 bg-green-500"></span>
              </span>
              <span className="text-xs font-bold text-gray-700 uppercase tracking-widest">Network Joined</span>
           </div>
        </header>

        <div className="p-8">
           
           {/* ==== INCIDENTS TAB ==== */}
           {activeTab === 'incidents' && (
             <div className="bg-white border border-gray-200 rounded-xl shadow-sm overflow-hidden">
                <table className="w-full text-left border-collapse">
                  <thead className="bg-gray-50 border-b border-gray-200">
                    <tr>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Classification</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Priority</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Status</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Reporter</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100">
                    {incidents.length > 0 ? incidents.map((inc, i) => (
                      <tr key={i} className="hover:bg-gray-50 transition-colors">
                        <td className="px-6 py-4">
                           <div className="text-sm font-bold text-gray-900">{inc.incidentTitle}</div>
                           <div className="text-xs text-gray-500 mt-1">{inc.location}</div>
                        </td>
                        <td className="px-6 py-4">
                           <span className={`inline-flex items-center px-2.5 py-1 rounded-md text-xs font-black tracking-widest uppercase ${
                             inc.priority === 'CRITICAL' ? 'bg-red-100 text-red-800' : 'bg-yellow-100 text-yellow-800'
                           }`}>{inc.priority}</span>
                        </td>
                        <td className="px-6 py-4 text-sm font-medium text-gray-600">{inc.status}</td>
                        <td className="px-6 py-4 text-sm text-gray-500">{inc.reporterName}</td>
                      </tr>
                    )) : <tr><td colSpan="4" className="px-6 py-12 text-center text-gray-500 font-medium">No active incidents in databank.</td></tr>}
                  </tbody>
                </table>
             </div>
           )}

           {/* ==== RESOURCES TAB ==== */}
           {activeTab === 'resources' && (
             <div className="space-y-8">
               
               {/* Controls */}
               <div className="flex justify-between items-center">
                  <h3 className="text-lg font-bold text-gray-800 border-l-4 border-blue-500 pl-3">Armory Inventory</h3>
                  <button onClick={() => setShowReqForm(true)} className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-lg text-sm font-bold shadow transition-colors">
                    + Ask for Resource
                  </button>
               </div>

               {/* Resource Table */}
               <div className="bg-white border border-gray-200 rounded-xl shadow-sm overflow-hidden">
                  <table className="w-full text-left border-collapse">
                    <thead className="bg-gray-50 border-b border-gray-200">
                      <tr>
                        <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Resource Type</th>
                        <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Readiness Check</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100">
                      {resources.length > 0 ? resources.map((res, i) => (
                        <tr key={i} className="hover:bg-gray-50">
                          <td className="px-6 py-4 text-sm text-gray-900 font-bold">{res.type}</td>
                          <td className="px-6 py-4">
                             <div className="flex items-center space-x-3">
                               <span className="text-sm font-medium text-gray-700 w-12">{res.quantity}</span>
                               <div className="w-48 bg-gray-200 rounded-full h-2">
                                  <div className="bg-blue-500 h-2 rounded-full" style={{width: `${Math.min(res.quantity, 100)}%`}}></div>
                               </div>
                             </div>
                          </td>
                        </tr>
                      )) : <tr><td colSpan="2" className="px-6 py-8 text-center text-gray-500">Inventory Empty.</td></tr>}
                    </tbody>
                  </table>
               </div>

               {/* Requested Resources Tracker */}
               <h3 className="text-lg font-bold text-gray-800 border-l-4 border-yellow-500 pl-3 pt-6">Active Incoming Requests</h3>
               <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {reqResources.length > 0 ? reqResources.map((req, i) => (
                    <div key={i} className="bg-white border border-yellow-200 shadow-sm p-5 rounded-xl flex justify-between items-center">
                       <div>
                         <p className="text-sm font-bold text-gray-900">{req.type}</p>
                         <p className="text-xs text-yellow-600 mt-1 uppercase tracking-widest font-bold">Request Pending</p>
                       </div>
                       <div className="text-2xl font-black text-gray-300">x{req.quantity}</div>
                    </div>
                  )) : <div className="col-span-full p-6 text-center text-sm text-gray-500 border border-dashed rounded-xl">No active resource requests.</div>}
               </div>
             </div>
           )}

           {/* ==== VOLUNTEERS TAB ==== */}
           {activeTab === 'volunteers' && (
             <div className="space-y-6">
                
                <div className="flex space-x-4">
                   <div className="bg-white border border-gray-200 p-5 rounded-xl shadow-sm w-48">
                      <p className="text-xs text-gray-500 uppercase tracking-wider font-bold mb-1">Total Force</p>
                      <p className="text-3xl font-black text-blue-600">{volunteers.length}</p>
                   </div>
                   <div className="bg-white border border-gray-200 p-5 rounded-xl shadow-sm w-48">
                      <p className="text-xs text-gray-500 uppercase tracking-wider font-bold mb-1">Available</p>
                      <p className="text-3xl font-black text-green-600">
                        {volunteers.filter(v => v.status?.toLowerCase() === 'available').length}
                      </p>
                   </div>
                </div>

                <div className="bg-white border border-gray-200 rounded-xl shadow-sm overflow-hidden">
                  <table className="w-full text-left border-collapse">
                    <thead className="bg-gray-50 border-b border-gray-200">
                      <tr>
                        <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Operative Identity</th>
                        <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Classification</th>
                        <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-wider">Status Lock</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100">
                      {volunteers.length > 0 ? volunteers.map((vol, i) => (
                        <tr key={i} className="hover:bg-gray-50 transition-colors">
                          <td className="px-6 py-4">
                             <p className="text-sm font-bold text-gray-900">{vol.name}</p>
                             <p className="text-xs text-gray-500">{vol.contact}</p>
                          </td>
                          <td className="px-6 py-4 text-sm text-gray-700 font-medium">{vol.skill}</td>
                          <td className="px-6 py-4">
                            <span className={`inline-flex items-center px-2.5 py-1 text-xs font-bold border rounded-lg ${
                              vol.status?.toLowerCase() === 'available' ? 'bg-green-50 border-green-200 text-green-700' : 'bg-gray-100 border-gray-300 text-gray-600'
                            }`}>
                              <span className={`w-1.5 h-1.5 rounded-full mr-2 ${vol.status?.toLowerCase() === 'available' ? 'bg-green-500' : 'bg-gray-400'}`}></span>
                              {vol.status || 'Unknown'}
                            </span>
                          </td>
                        </tr>
                      )) : <tr><td colSpan="3" className="px-6 py-8 text-center text-sm text-gray-500">No volunteers logged.</td></tr>}
                    </tbody>
                  </table>
               </div>
             </div>
           )}

           {/* ==== SHELTERS TAB ==== */}
           {activeTab === 'shelters' && (
             <div className="space-y-6">
                <div className="bg-white border border-gray-200 rounded-xl shadow-sm overflow-hidden">
                  <table className="w-full text-left border-collapse">
                    <thead className="bg-indigo-50 border-b border-indigo-100">
                      <tr>
                        <th className="px-6 py-4 text-xs font-bold text-indigo-700 uppercase tracking-wider">Facility Name</th>
                        <th className="px-6 py-4 text-xs font-bold text-indigo-700 uppercase tracking-wider">Location / Direct Contact</th>
                        <th className="px-6 py-4 text-xs font-bold text-indigo-700 uppercase tracking-wider text-right">Available Capacity</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100">
                      {shelters.length > 0 ? shelters.map((sh, i) => (
                        <tr key={i} className="hover:bg-gray-50 transition-colors">
                          <td className="px-6 py-4 text-sm font-bold text-gray-900">{sh.name}</td>
                          <td className="px-6 py-4">
                             <div className="text-sm font-medium text-gray-700">{sh.location}</div>
                             <div className="text-xs text-gray-500 mt-1">Contact: {sh.contact}</div>
                          </td>
                          <td className="px-6 py-4 text-right">
                            <span className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-black ${
                              sh.availableCapacity > 10 ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                            }`}>
                              {sh.availableCapacity} / {sh.capacity} Beds
                            </span>
                          </td>
                        </tr>
                      )) : <tr><td colSpan="3" className="px-6 py-12 text-center text-sm font-medium text-gray-500">No active shelters established.</td></tr>}
                    </tbody>
                  </table>
               </div>
             </div>
           )}
        </div>
      </main>

      {/* --- MODALS --- */}
      
      {/* 1. SOS Report Modal */}
      {showReportForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-gray-900/60 backdrop-blur-sm p-4">
           <form onSubmit={submitReport} className="bg-white rounded-2xl w-full max-w-lg shadow-2xl overflow-hidden">
              <div className="bg-red-600 px-6 py-5 flex justify-between items-center">
                 <h3 className="text-lg font-black text-white tracking-widest uppercase">Emergency Protocol</h3>
                 <button type="button" onClick={() => setShowReportForm(false)} className="text-red-200 hover:text-white transition-colors">&times;</button>
              </div>
              <div className="p-6 space-y-5">
                <div>
                  <label className="block text-sm font-bold text-gray-700 mb-1">Disaster Event Name</label>
                  <input type="text" required value={reportData.name} onChange={e => setReportData({...reportData, name: e.target.value})} className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-red-500 focus:border-red-500 outline-none transition-all" placeholder="E.g., House Fire, Severe Flooding"/>
                </div>
                <div>
                  <label className="block text-sm font-bold text-gray-700 mb-1">Detailed Log</label>
                  <textarea required value={reportData.description} onChange={e => setReportData({...reportData, description: e.target.value})} className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-red-500 focus:border-red-500 outline-none transition-all h-24 resize-none" placeholder="Elaborate on casualties, structural damage..."></textarea>
                </div>
                
                <div className="bg-red-50 p-4 rounded-xl border border-red-100">
                    <div className="flex justify-between items-center mb-3">
                       <span className="text-sm font-bold text-red-900">GPS Telemetry</span>
                       <button type="button" onClick={getLocation} className="text-xs bg-red-600 hover:bg-red-700 text-white px-3 py-1.5 rounded-md font-bold shadow-sm transition-colors">Target Lock</button>
                    </div>
                    <div className="grid grid-cols-2 gap-3">
                      <input type="text" readOnly value={reportData.latitude} className="w-full px-3 py-2 bg-white border border-red-200 rounded-lg text-sm text-gray-600 shadow-inner" placeholder="Latitude"/>
                      <input type="text" readOnly value={reportData.longitude} className="w-full px-3 py-2 bg-white border border-red-200 rounded-lg text-sm text-gray-600 shadow-inner" placeholder="Longitude"/>
                    </div>
                </div>
              </div>
              <div className="px-6 py-4 bg-gray-50 border-t border-gray-100 flex justify-end space-x-3">
                 <button type="button" onClick={() => setShowReportForm(false)} className="px-4 py-2 text-sm font-bold text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-100">Cancel</button>
                 <button type="submit" className="px-5 py-2 text-sm font-bold text-white bg-red-600 rounded-lg shadow hover:bg-red-700">Submit to Grid</button>
              </div>
           </form>
        </div>
      )}

      {/* 2. Request Resource Modal */}
      {showReqForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-gray-900/60 backdrop-blur-sm p-4">
           <form onSubmit={submitResourceRequest} className="bg-white rounded-2xl w-full max-w-sm shadow-2xl overflow-hidden">
              <div className="bg-blue-600 px-6 py-5 flex justify-between items-center">
                 <h3 className="text-lg font-black text-white tracking-widest uppercase">Request Supply or Personnel</h3>
                 <button type="button" onClick={() => setShowReqForm(false)} className="text-blue-200 hover:text-white transition-colors">&times;</button>
              </div>
              <div className="p-6 space-y-5">
                <div>
                  <label className="block text-sm font-bold text-gray-700 mb-1">Item or Personnel Required</label>
                  <input type="text" required value={reqData.type} onChange={e => setReqData({...reqData, type: e.target.value})} className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all" placeholder="E.g., Blankets, MedKits, 5 Paramedics"/>
                </div>
                <div>
                  <label className="block text-sm font-bold text-gray-700 mb-1">Quantity</label>
                  <input type="number" min="1" required value={reqData.quantity} onChange={e => setReqData({...reqData, quantity: e.target.value})} className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all" placeholder="Units required"/>
                </div>
              </div>
              <div className="px-6 py-4 bg-gray-50 border-t border-gray-100 flex justify-end space-x-3">
                 <button type="button" onClick={() => setShowReqForm(false)} className="px-4 py-2 text-sm font-bold text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-100">Cancel</button>
                 <button type="submit" className="px-5 py-2 text-sm font-bold text-white bg-blue-600 rounded-lg shadow hover:bg-blue-700">Submit Request</button>
              </div>
           </form>
        </div>
      )}

      {/* 3. Join Volunteer Modal */}
      {showVolForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-gray-900/60 backdrop-blur-sm p-4">
           <form onSubmit={registerVolunteer} className="bg-white rounded-2xl w-full max-w-sm shadow-2xl overflow-hidden">
              <div className="bg-slate-800 px-6 py-5 flex justify-between items-center">
                 <h3 className="text-lg font-black text-white tracking-widest uppercase">Enlist as Volunteer</h3>
                 <button type="button" onClick={() => setShowVolForm(false)} className="text-slate-400 hover:text-white transition-colors">&times;</button>
              </div>
              <div className="p-6 space-y-4">
                <div>
                  <label className="block text-sm font-bold text-gray-700 mb-1">Full Identity</label>
                  <input type="text" required value={volData.name} onChange={e => setVolData({...volData, name: e.target.value})} className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-slate-500 outline-none transition-all" placeholder="E.g., John Doe"/>
                </div>
                <div>
                  <label className="block text-sm font-bold text-gray-700 mb-1">Contact Terminal (Phone/Email)</label>
                  <input type="text" required value={volData.contact} onChange={e => setVolData({...volData, contact: e.target.value})} className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-slate-500 outline-none transition-all" placeholder="123-456-7890"/>
                </div>
                <div>
                  <label className="block text-sm font-bold text-gray-700 mb-1">Primary Skill / Asset</label>
                  <select required value={volData.skill} onChange={e => setVolData({...volData, skill: e.target.value})} className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-slate-500 outline-none transition-all">
                    <option value="" disabled>Select Qualification</option>
                    <option value="Paramedic">Medical / Paramedic</option>
                    <option value="Search & Rescue">Search & Rescue</option>
                    <option value="Logistics/Driver">Logistics / Heavy Driver</option>
                    <option value="Communications">Communications / Dispatch</option>
                    <option value="General Labor">General Labor / Debris Clearing</option>
                  </select>
                </div>
              </div>
              <div className="px-6 py-4 bg-gray-50 border-t border-gray-100 flex justify-end space-x-3">
                 <button type="button" onClick={() => setShowVolForm(false)} className="px-4 py-2 text-sm font-bold text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-100">Cancel</button>
                 <button type="submit" className="px-5 py-2 text-sm font-bold text-slate-900 bg-teal-400 hover:bg-teal-500 rounded-lg shadow transition-colors">Join Force</button>
              </div>
           </form>
        </div>
      )}

    </div>
  );
};

export default UserDash;
