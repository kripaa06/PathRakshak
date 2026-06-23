const { PrismaClient } = require('@prisma/client');
const prisma = new PrismaClient();
const fs = require('fs');
const path = require('path');

const NEIGHBORHOODS = ['Downtown', 'Uptown', 'Industrial District', 'Suburban Sector', 'Financial District', 'Harbor Area', 'Residential Heights', 'Central Park Zone'];
const STREETS = ['5th Avenue', 'Broadway', 'Main Street', 'Oak Road', 'Pine Street', 'Elm Boulevard', 'Market Street', 'Park Lane', 'Sunset Strip', 'Grand Avenue'];
const VEHICLES = ['Sedan', 'SUV', 'Motorcycle', 'Truck', 'Bus'];
const VIOLATIONS = ['Speeding', 'Red Light Violation', 'Reckless Driving', 'Illegal Parking', 'DUI'];

async function seedDatabase() {
  console.log('Starting database seeding...');

  // 1. Read dispatch matrix to find unique hotspot IDs
  const matrixPath = path.join(__dirname, '../dispatch_matrix.json');
  let uniqueHotspotIds = new Set();
  
  if (fs.existsSync(matrixPath)) {
    try {
      const matrixData = JSON.parse(fs.readFileSync(matrixPath, 'utf8'));
      matrixData.forEach(item => {
        if (item.hotspot_id) {
          uniqueHotspotIds.add(item.hotspot_id);
        }
      });
    } catch (e) {
      console.error('Failed to parse dispatch_matrix.json, using fallback IDs', e);
    }
  }

  // Fallback if matrix file is empty or missing
  if (uniqueHotspotIds.size === 0) {
    for (let i = 1; i <= 50; i++) {
      uniqueHotspotIds.add(i);
    }
  }

  // Limit unique hotspots to seed so the database doesn't get flooded in free tier PostgreSQL plans
  const idsToSeed = Array.from(uniqueHotspotIds).slice(0, 100);
  console.log(`Seeding ${idsToSeed.length} hotspots.`);

  // 2. Seed Hotspots using hotspots_master.json
  const hotspotsMasterPath = path.join(__dirname, '../hotspots_master.json');
  let hotspotsMaster = [];
  if (fs.existsSync(hotspotsMasterPath)) {
    try {
      hotspotsMaster = JSON.parse(fs.readFileSync(hotspotsMasterPath, 'utf8'));
    } catch (e) {
      console.error('Failed to parse hotspots_master.json', e);
    }
  }
  
  // Index master hotspots by ID for quick O(1) lookup
  const hotspotMasterIndex = {};
  hotspotsMaster.forEach(hp => {
    hotspotMasterIndex[hp.id] = hp;
  });

  const hotspotData = [];
  for (const id of idsToSeed) {
    const masterData = hotspotMasterIndex[id];
    
    // Default fallback values if ID not found in master JSON
    let location = `Unknown Location (ID: ${id})`;
    let lat = 12.9716; // Central Bangalore fallback
    let lng = 77.5946;
    
    if (masterData) {
      location = masterData.location;
      lat = masterData.lat;
      lng = masterData.lng;
    }
    
    // We still generate dynamic severity scores for testing since the master doesn't provide them
    const severity_score = 1.0 + (((id * 7) % 90) / 10);
    
    let risk_level = 'Low';
    if (severity_score >= 8.5) risk_level = 'Critical';
    else if (severity_score >= 6.0) risk_level = 'High';
    else if (severity_score >= 3.0) risk_level = 'Medium';

    hotspotData.push({
      id,
      location,
      lat,
      lng,
      severity_score,
      risk_level
    });
  }

  for (const data of hotspotData) {
    await prisma.hotspot.upsert({
      where: { id: data.id },
      update: data,
      create: data
    });
  }

  // 3. Seed Officers from officers.csv
  console.log('Seeding officers from officers.csv...');
  const officersPath = path.join(__dirname, '../officers.csv');
  
  if (fs.existsSync(officersPath)) {
    const csvData = fs.readFileSync(officersPath, 'utf8').trim().split('\n');
    // Skip header row
    const lines = csvData.slice(1);
    
    // Regex to split by comma outside quotes
    const regex = /,(?=(?:(?:[^"]*"){2})*[^"]*$)/;
    
    // Limit to 50 officers so we don't overwhelm the free-tier database during tests
    for (let i = 0; i < Math.min(lines.length, 50); i++) {
      const line = lines[i];
      if (!line) continue;
      
      const parts = line.split(regex).map(val => val.replace(/^"|"$/g, '').trim());
      // Columns: id,name,badge_number,firebase_uid,status,lat,lng,performance_score,phone,police_station
      if (parts.length >= 8) {
        const name = parts[1];
        const firebase_uid = parts[3];
        const status = parts[4];
        const lat = parseFloat(parts[5]);
        const lng = parseFloat(parts[6]);
        const performance_score = parseFloat(parts[7]);
        const email = `${name.toLowerCase().replace(/\s+/g, '.')}@citypd.gov`;

        await prisma.officer.upsert({
          where: { firebase_uid: firebase_uid },
          update: {
            name,
            email,
            role: 'Patrol',
            rank: 'Officer',
            status,
            lat,
            lng,
            performance_score
          },
          create: {
            firebase_uid,
            name,
            email,
            role: 'Patrol',
            rank: 'Officer',
            status,
            lat,
            lng,
            performance_score
          }
        });
      }
    }
  } else {
    console.warn("officers.csv not found. Skipping officer population.");
  }


  // 4. Seed Violations
  console.log('Seeding violations...');
  for (let i = 1; i <= 20; i++) {
    const neighborhood = NEIGHBORHOODS[(i * 2) % NEIGHBORHOODS.length];
    const street1 = STREETS[(i * 4) % STREETS.length];
    const street2 = STREETS[(i * 5) % STREETS.length];
    const location = `${neighborhood} - Intersection of ${street1} & ${street2}`;
    
    const vehicle_type = VEHICLES[i % VEHICLES.length];
    const violation_type = VIOLATIONS[(i * 3) % VIOLATIONS.length];
    const impact_score = 1.0 + ((i * 3.1) % 9);
    
    const timestamp = new Date();
    timestamp.setHours(timestamp.getHours() - (i * 4));

    await prisma.violation.upsert({
      where: { id: i },
      update: {
        location,
        vehicle_type,
        violation_type,
        impact_score,
        timestamp
      },
      create: {
        id: i,
        location,
        vehicle_type,
        violation_type,
        impact_score,
        timestamp
      }
    });
  }

  console.log('Seeding completed successfully!');
}

module.exports = seedDatabase;
