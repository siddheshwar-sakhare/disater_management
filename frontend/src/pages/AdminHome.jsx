import React, { useEffect, useState } from 'react';
import axios from 'axios';

const AdminHome = () => {
  const [stats, setStats] = useState({ incidents: '-', volunteers: '-', resources: '-' });
  const [activeTab, setActiveTab] = useState('overview');

  const [reqResources, setReqResources] = useState([]);
  const [volunteers, setVolunteers] = useState([]);

  useEffect(() => {
    fetchStats();
    if (activeTab === 'logistics') fetchReqResources();
    if (activeTab === 'personnel') fetchVolunteers();
  }, [activeTab]);

  const fetchStats = async () => {
    try {
      const p1 = axios.get('http://localhost:7000/api/incident/count').catch(() => ({ data: { count: '-' } }));
      const p2 = axios.get('http://localhost:7000/api/volunteer/count').catch(() => ({ data: { count: '-' } }));
      const p3 = axios.get('http://localhost:7000/api/resource/count').catch(() => ({ data: { count: '-' } }));
      
      const [res1, res2, res3] = await Promise.all([p1, p2, p3]);
      setStats({
        incidents: res1.data.count || 24,
        volunteers: res2.data.count || 142,
        resources: res3.data.count || 890
      });
    } catch (err) { console.error('Failed to fetch stats', err); }
  };

  const fetchReqResources = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/req-res');
      setReqResources(res.data);
    } catch (err) { console.error('Error fetching req-res', err); }
  };

  const fetchVolunteers = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/volunteers');
      setVolunteers(res.data);
    } catch (err) { console.error('Error fetching volunteers', err); }
  };

  // --- ADMIN AUTHORITIES ---

  // 1. Dispatching/Fulfilling a Request
  const dispatchRequest = async (id) => {
    if (!window.confirm("Approve and Dispatch this request?")) return;
    try {
      await axios.delete(`http://localhost:7000/api/req-res/${id}`);
      fetchReqResources();
    } catch (err) {
      alert('Failed to dispatch request.');
      console.error(err);
    }
  };

  // 2. Commanding a Volunteer
  const assignVolunteer = async (vol) => {
    try {
      const newStatus = vol.status?.toLowerCase() === 'available' ? 'Deployed' : 'Available';
      
      const formData = new FormData();
      formData.append('id', vol.id);
      formData.append('name', vol.name);
      formData.append('contact', vol.contact);
      formData.append('skill', vol.skill);
      formData.append('status', newStatus);

      await axios.put(`http://localhost:7000/api/volunteers/${vol.id}`, formData);
      fetchVolunteers(); // Refresh
    } catch (err) {
      alert('Failed to reassign personnel!');
      console.error(err);
    }
  };

  return (
    <div className="min-h-screen bg-[#F3F4F6] text-gray-900 font-sans flex flex-col">
      
      {/* Top Navigation */}
      <header className="bg-white border-b border-gray-200 shadow-sm sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16 items-center">
            <div className="flex items-center">
              <div className="flex-shrink-0 flex items-center justify-center w-8 h-8 rounded bg-blue-600 text-white font-bold text-lg">A</div>
              <span className="ml-3 text-xl font-semibold text-gray-900 tracking-tight">Admin<span className="text-blue-600">Portal</span></span>
            </div>
            
            <nav className="flex space-x-2">
              {['Overview', 'Logistics', 'Personnel'].map((item) => (
                <button 
                  key={item} 
                  onClick={() => setActiveTab(item.toLowerCase())}
                  className={`px-4 py-2 rounded-lg text-sm font-bold transition-all ${activeTab === item.toLowerCase() ? 'bg-blue-600 text-white shadow-sm' : 'text-gray-600 hover:text-gray-900 hover:bg-gray-100'}`}
                >
                  {item}
                </button>
              ))}
            </nav>
            
            <div className="flex items-center">
              <div className="flex items-center space-x-2 bg-green-50 border border-green-200 px-3 py-1.5 rounded-full">
                <span className="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span>
                <span className="text-xs font-black text-green-700 uppercase tracking-widest">Authority Active</span>
              </div>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content Area */}
      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8">
        
        {/* ==== OVERVIEW TAB ==== */}
        {activeTab === 'overview' && (
          <div className="space-y-6 animate-fade-in text-left">
            <div className="flex justify-between items-end">
              <div>
                <h2 className="text-3xl font-black text-gray-900 tracking-tight">Global Dashboard</h2>
                <p className="text-sm text-gray-500 mt-1 font-medium">Real-time metrics from all active zones.</p>
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {[
                { title: 'Active Incidents', value: stats.incidents, type: 'critical', trend: 'Requires Review' },
                { title: 'Field Personnel', value: stats.volunteers, type: 'info', trend: 'Standby & Deployed' },
                { title: 'Resources Dispatched', value: stats.resources, type: 'success', trend: 'Logistics stable' }
              ].map((card, i) => (
                <div key={i} className="bg-white rounded-2xl shadow-sm border border-gray-200 p-6 flex flex-col relative overflow-hidden">
                   {card.type === 'critical' && <div className="absolute top-0 left-0 w-full h-1 bg-red-500"></div>}
                   {card.type === 'info' && <div className="absolute top-0 left-0 w-full h-1 bg-blue-500"></div>}
                   {card.type === 'success' && <div className="absolute top-0 left-0 w-full h-1 bg-green-500"></div>}
                   
                   <dt className="text-xs font-bold uppercase tracking-widest text-gray-500 truncate">{card.title}</dt>
                   <dd className="mt-2 text-5xl font-black text-gray-900">{card.value}</dd>
                   <p className="mt-4 text-xs font-semibold text-gray-400">{card.trend}</p>
                </div>
              ))}
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-2 bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden flex flex-col">
                <div className="px-6 py-4 border-b border-gray-200 bg-gray-50">
                  <h3 className="text-sm font-black uppercase tracking-widest text-gray-700">Geographic Radar</h3>
                </div>
                <div className="flex-1 bg-gray-100 min-h-[400px]">
                  <iframe title="Map" width="100%" height="100%" frameBorder="0" scrolling="no" className="block" src="https://www.openstreetmap.org/export/embed.html?bbox=-180.000000%2C-90.000000%2C180.000000%2C90.000000&layer=mapnik"></iframe>
                </div>
              </div>

              <div className="bg-white rounded-2xl shadow-sm border border-gray-200 flex flex-col">
                <div className="px-6 py-4 border-b border-gray-200 bg-gray-50">
                  <h3 className="text-sm font-black uppercase tracking-widest text-gray-700">System Logs</h3>
                </div>
                <div className="flex-1 overflow-y-auto p-4 space-y-4 max-h-[400px]">
                   {[
                     { time: '10:42 AM', msg: 'New Flood reported in Sector 7.', tag: 'Alert' },
                     { time: '10:39 AM', msg: 'Medical Unit deployed to Grid 12.', tag: 'Update' },
                     { time: '10:15 AM', msg: 'System integrity checked.', tag: 'System' }
                   ].map((log, i) => (
                      <div key={i} className="flex flex-col space-y-1 pb-3 border-b border-gray-100 last:border-0 text-left">
                         <div className="flex justify-between items-center">
                            <span className={`text-[10px] font-black uppercase tracking-widest px-2 py-0.5 rounded-md ${log.tag === 'Alert' ? 'bg-red-100 text-red-700' : 'bg-gray-100 text-gray-600'}`}>{log.tag}</span>
                            <span className="text-xs font-semibold text-gray-400">{log.time}</span>
                         </div>
                         <p className="text-sm font-medium text-gray-800">{log.msg}</p>
                      </div>
                   ))}
                </div>
              </div>
            </div>
          </div>
        )}

        {/* ==== LOGISTICS TAB ==== */}
        {activeTab === 'logistics' && (
          <div className="space-y-6 animate-fade-in text-left">
            <div>
              <h2 className="text-3xl font-black text-gray-900 tracking-tight">Logistics Command Desk</h2>
              <p className="text-sm text-gray-500 mt-1 font-medium">Review and dispatch citizen resource requests.</p>
            </div>

            <div className="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden">
                <table className="w-full text-left border-collapse">
                  <thead className="bg-gray-50 border-b border-gray-200">
                    <tr>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-widest">Requested Item / Personnel</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-widest">Quantity</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-widest">Status</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-widest text-right">Admin Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100">
                    {reqResources.length > 0 ? reqResources.map((req, i) => (
                      <tr key={i} className="hover:bg-gray-50 transition-colors">
                        <td className="px-6 py-4 text-sm font-black text-gray-900">{req.type}</td>
                        <td className="px-6 py-4 text-lg font-black text-gray-600">x{req.quantity}</td>
                        <td className="px-6 py-4">
                           <span className="inline-flex items-center px-2.5 py-1 text-xs font-black uppercase tracking-widest text-yellow-800 bg-yellow-100 rounded-md">
                             Pending Approval
                           </span>
                        </td>
                        <td className="px-6 py-4 text-right">
                           <button 
                             onClick={() => dispatchRequest(req.id)}
                             className="bg-blue-600 hover:bg-blue-700 text-white text-xs font-bold px-4 py-2 rounded-lg shadow transition-colors"
                           >
                             Approve & Dispatch
                           </button>
                        </td>
                      </tr>
                    )) : <tr><td colSpan="4" className="px-6 py-12 text-center text-sm font-medium text-gray-500">No active logistics requests.</td></tr>}
                  </tbody>
                </table>
             </div>
          </div>
        )}

        {/* ==== PERSONNEL TAB ==== */}
        {activeTab === 'personnel' && (
          <div className="space-y-6 animate-fade-in text-left">
            <div>
              <h2 className="text-3xl font-black text-gray-900 tracking-tight">Personnel Assignment Protocol</h2>
              <p className="text-sm text-gray-500 mt-1 font-medium">Manage and deploy registered volunteers from the database.</p>
            </div>

            <div className="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden">
                <table className="w-full text-left border-collapse">
                  <thead className="bg-gray-50 border-b border-gray-200">
                    <tr>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-widest">Operative Identity</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-widest">Skill Set</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-widest">Deployment Status</th>
                      <th className="px-6 py-4 text-xs font-bold text-gray-500 uppercase tracking-widest text-right">Command Override</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100">
                    {volunteers.length > 0 ? volunteers.map((vol, i) => (
                      <tr key={i} className="hover:bg-gray-50 transition-colors">
                        <td className="px-6 py-4">
                           <div className="text-sm font-black text-gray-900">{vol.name}</div>
                           <div className="text-xs font-medium text-gray-500">{vol.contact}</div>
                        </td>
                        <td className="px-6 py-4 text-sm font-bold text-gray-700">{vol.skill}</td>
                        <td className="px-6 py-4">
                           <span className={`inline-flex items-center px-2.5 py-1 text-xs font-black tracking-widest uppercase rounded-md ${
                             vol.status?.toLowerCase() === 'available' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                           }`}>
                             {vol.status?.toLowerCase() === 'available' ? 'Standby' : 'Deployed'}
                           </span>
                        </td>
                        <td className="px-6 py-4 text-right">
                           <button 
                             onClick={() => assignVolunteer(vol)}
                             className={`text-xs font-bold px-4 py-2 rounded-lg shadow-sm transition-colors ${
                               vol.status?.toLowerCase() === 'available' 
                               ? 'bg-gray-800 hover:bg-gray-900 text-white' 
                               : 'bg-white border border-gray-300 text-gray-700 hover:bg-gray-50'
                             }`}
                           >
                             {vol.status?.toLowerCase() === 'available' ? 'Assign Request' : 'Recall to Base'}
                           </button>
                        </td>
                      </tr>
                    )) : <tr><td colSpan="4" className="px-6 py-12 text-center text-sm font-medium text-gray-500">No personnel registered in system.</td></tr>}
                  </tbody>
                </table>
             </div>
          </div>
        )}

      </main>
    </div>
  );
};

export default AdminHome;
