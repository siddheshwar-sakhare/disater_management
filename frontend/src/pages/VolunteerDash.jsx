import React, { useState, useEffect } from 'react';
import axios from 'axios';

const VolunteerDash = () => {
  const [volunteers, setVolunteers] = useState([]);
  const [incidents, setIncidents] = useState([]);
  const [activeVolunteerId, setActiveVolunteerId] = useState('');
  
  // The currently "logged in" volunteer
  const activeVolunteer = volunteers.find(v => v.id.toString() === activeVolunteerId.toString());

  useEffect(() => {
    fetchVolunteers();
    fetchIncidents();
    
    // Auto-refresh incidents every 30 seconds for live updates
    const interval = setInterval(() => fetchIncidents(), 30000);
    return () => clearInterval(interval);
  }, []);

  const fetchVolunteers = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/volunteers');
      setVolunteers(res.data);
    } catch (err) { console.error('Error fetching volunteers', err); }
  };

  const fetchIncidents = async () => {
    try {
      const res = await axios.get('http://localhost:7000/api/disaster-reports');
      setIncidents(res.data);
    } catch (err) { console.error('Error fetching incidents', err); }
  };

  const toggleDutyStatus = async () => {
    if (!activeVolunteer) return;
    try {
      const newStatus = activeVolunteer.status?.toLowerCase() === 'available' ? 'Deployed' : 'Available';
      
      const formData = new FormData();
      formData.append('id', activeVolunteer.id);
      formData.append('name', activeVolunteer.name);
      formData.append('contact', activeVolunteer.contact);
      formData.append('skill', activeVolunteer.skill);
      formData.append('status', newStatus);

      await axios.put(`http://localhost:7000/api/volunteers/${activeVolunteer.id}`, formData);
      fetchVolunteers(); // Refresh to get updated status
    } catch (err) {
      alert('Network Error: Could not update duty status.');
      console.error(err);
    }
  };

  return (
    <div className="min-h-screen bg-slate-900 text-slate-100 font-sans flex flex-col">
      
      {/* Top Header */}
      <header className="bg-slate-800 border-b border-slate-700 shadow-md sticky top-0 z-50">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex flex-col md:flex-row justify-between h-auto md:h-16 py-4 md:py-0 items-center">
            
            <div className="flex items-center mb-4 md:mb-0">
              <div className="flex-shrink-0 flex items-center justify-center w-8 h-8 rounded bg-teal-500 text-white font-black text-lg shadow-[0_0_15px_rgba(20,184,166,0.5)]">
                V
              </div>
              <span className="ml-3 text-xl font-bold text-white tracking-tight">Operative<span className="text-teal-400">Terminal</span></span>
            </div>
            
            <div className="flex items-center w-full md:w-auto">
              <label className="text-sm font-bold text-slate-400 mr-3 uppercase tracking-wider hidden md:block">Identity Override:</label>
              <select 
                value={activeVolunteerId} 
                onChange={(e) => setActiveVolunteerId(e.target.value)}
                className="w-full md:w-64 bg-slate-900 border border-slate-600 text-white text-sm rounded-lg focus:ring-teal-500 focus:border-teal-500 block p-2.5 font-bold shadow-inner outline-none transition-all"
              >
                <option value="">-- Select Operative ID --</option>
                {volunteers.map(vol => (
                  <option key={vol.id} value={vol.id}>{vol.name} ({vol.skill})</option>
                ))}
              </select>
            </div>

          </div>
        </div>
      </header>

      {/* Main Terminal View */}
      <main className="flex-1 max-w-6xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8">
        
        {!activeVolunteerId ? (
          <div className="flex items-center justify-center h-96 border-2 border-dashed border-slate-700 rounded-2xl">
             <div className="text-center">
                <svg className="mx-auto h-12 w-12 text-slate-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 11c0 3.517-1.009 6.799-2.753 9.571m-3.44-2.04l.054-.09A13.916 13.916 0 008 11a4 4 0 118 0c0 1.017-.07 2.019-.203 3m-2.118 6.844A21.88 21.88 0 0015.171 17m3.839 1.132c.645-2.266.99-4.659.99-7.132A8 8 0 008 4.07M3 15.364c.64-1.319 1-2.8 1-4.364 0-1.457.39-2.823 1.07-4" /></svg>
                <h3 className="text-lg font-bold text-slate-400">Authorization Required</h3>
                <p className="text-sm text-slate-500 mt-1">Please select an operative identity from the top menu to access the grid.</p>
             </div>
          </div>
        ) : (
          <div className="space-y-6 animate-fade-in">
            
            {/* Status Panel */}
            <div className={`rounded-2xl p-6 border shadow-lg relative overflow-hidden ${
              activeVolunteer?.status?.toLowerCase() === 'available' 
              ? 'bg-teal-900/20 border-teal-500/30' 
              : 'bg-rose-900/20 border-rose-500/30'
            }`}>
               
               <div className="grid md:grid-cols-2 gap-6 items-center z-10 relative">
                 <div>
                   <h2 className="text-sm font-black uppercase tracking-widest text-slate-400">Current Assignment Status</h2>
                   <div className="mt-2 flex items-center">
                     <span className={`flex h-4 w-4 relative mr-3`}>
                        <span className={`animate-ping absolute inline-flex h-full w-full rounded-full opacity-75 ${activeVolunteer?.status?.toLowerCase() === 'available' ? 'bg-teal-400' : 'bg-rose-400'}`}></span>
                        <span className={`relative inline-flex rounded-full h-4 w-4 ${activeVolunteer?.status?.toLowerCase() === 'available' ? 'bg-teal-500' : 'bg-rose-500'}`}></span>
                     </span>
                     <span className={`text-4xl font-black ${
                       activeVolunteer?.status?.toLowerCase() === 'available' ? 'text-teal-400' : 'text-rose-400'
                     }`}>
                       {activeVolunteer?.status?.toLowerCase() === 'available' ? 'STANDBY' : 'DEPLOYED'}
                     </span>
                   </div>
                   <p className="mt-2 text-slate-300 text-sm font-medium">
                     {activeVolunteer?.status?.toLowerCase() === 'available' 
                       ? 'You are awaiting orders from Command Admin. Review active incidents below.' 
                       : 'You have been dispatched to an active sector. Complete your objective.'}
                   </p>
                 </div>

                 <div className="flex md:justify-end">
                    <button 
                      onClick={toggleDutyStatus}
                      className={`px-8 py-4 rounded-xl font-black text-sm uppercase tracking-widest transition-all shadow-lg active:scale-95 ${
                        activeVolunteer?.status?.toLowerCase() === 'available'
                        ? 'bg-rose-600 hover:bg-rose-500 text-white shadow-[0_0_20px_rgba(225,29,72,0.4)]'
                        : 'bg-teal-600 hover:bg-teal-500 text-white shadow-[0_0_20px_rgba(13,148,136,0.4)]'
                      }`}
                    >
                      {activeVolunteer?.status?.toLowerCase() === 'available' ? 'Force Manual Deployment' : 'Mark Assignment Complete'}
                    </button>
                 </div>
               </div>
            </div>

            {/* Incidents Feed */}
            <div>
               <h3 className="text-xl font-bold text-white mb-4 flex items-center">
                  Live Incident Feed
                  <span className="ml-3 bg-slate-800 text-slate-400 px-2.5 py-0.5 rounded-full text-xs font-black border border-slate-700">LIVE</span>
               </h3>
               
               <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {incidents.length > 0 ? incidents.map((inc, i) => (
                    <div key={i} className="bg-slate-800 rounded-xl p-5 border border-slate-700 shadow-md hover:border-slate-500 transition-colors group">
                       <div className="flex justify-between items-start mb-3">
                          <span className={`inline-flex items-center px-2 py-0.5 rounded text-[10px] font-black uppercase tracking-widest ${
                            inc.priority === 'CRITICAL' ? 'bg-red-900/50 text-red-400 border border-red-800' : 'bg-amber-900/50 text-amber-400 border border-amber-800'
                          }`}>
                            Severity {inc.priority}
                          </span>
                          <span className="text-xs font-bold text-slate-500">{inc.incidentDateTime?.split('T')[1] || 'Just Now'}</span>
                       </div>
                       
                       <h4 className="text-lg font-bold text-white mb-1 group-hover:text-teal-400 transition-colors">{inc.incidentTitle}</h4>
                       <p className="text-sm text-slate-400 bg-slate-900 p-2 rounded-lg font-mono mb-4 border border-slate-800 relative">
                          <svg className="w-3 h-3 absolute top-3 left-2 text-slate-500" fill="currentColor" viewBox="0 0 20 20"><path fillRule="evenodd" d="M5.05 4.05a7 7 0 119.9 9.9L10 18.9l-4.95-4.95a7 7 0 010-9.9zM10 11a2 2 0 100-4 2 2 0 000 4z" clipRule="evenodd"></path></svg>
                          <span className="pl-4">{inc.location}</span>
                       </p>
                       
                       <p className="text-sm text-slate-300 line-clamp-2">{inc.description}</p>
                    </div>
                  )) : (
                    <div className="col-span-full border border-dashed border-slate-700 rounded-xl p-8 text-center bg-slate-800/50">
                       <p className="text-slate-500 font-medium text-sm">No active incidents in the databank. Sector is clear.</p>
                    </div>
                  )}
               </div>
            </div>

          </div>
        )}

      </main>
    </div>
  );
};

export default VolunteerDash;
