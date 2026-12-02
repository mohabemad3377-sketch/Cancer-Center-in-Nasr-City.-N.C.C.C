package com.example

import com.example.data.catalog.ClinicCatalog
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicCatalogTest {
    @Test
    fun catalog_hasValidDepartmentsAndDoctors() {
        val deptIds = ClinicCatalog.departments.map { it.id }.toSet()
        assertTrue(deptIds.isNotEmpty())
        assertTrue(ClinicCatalog.doctors.isNotEmpty())
        ClinicCatalog.doctors.forEach { doctor ->
            assertTrue("Doctor ${doctor.id} specialty missing", doctor.specialtyId in deptIds)
            assertTrue("Doctor ${doctor.id} fee invalid", doctor.feeUsd > 0)
            assertTrue("Doctor ${doctor.id} slots empty", doctor.availableSlots.isNotEmpty())
            assertTrue("Doctor ${doctor.id} Arabic name empty", doctor.nameAr.isNotBlank())
            assertTrue("Doctor ${doctor.id} English name empty", doctor.nameEn.isNotBlank())
        }
    }
}
