package me.bristermitten.ppm.service

import me.bristermitten.ppm.entity.PackageId
import me.bristermitten.ppm.repository.PackageRepository

interface OnlinePackageManager<Id : PackageId> : PackageRepository<Id>, PackageManager<Id>

class AggregateOnlinePackageManager<Id : PackageId>(
	private val repo: PackageRepository<Id>,
	private val manager: PackageManager<Id>
) : OnlinePackageManager<Id>, PackageRepository<Id> by repo, PackageManager<Id> by manager